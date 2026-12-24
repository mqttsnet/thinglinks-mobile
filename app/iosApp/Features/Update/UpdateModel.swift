import Foundation
import Observation
@preconcurrency import Shared

/// 版本检查。查不到时当作不用更新，不影响使用
@MainActor
@Observable
final class UpdateModel {
    private var update: Update?
    private var checkedAt: Date?
    private let checker: VersionChecker
    private let store: URL

    /// - Parameter source: 从哪里取版本要求，没有时不检查
    init(config: AppConfig, source: (any VersionSource)? = nil) {
        checker = VersionChecker(current: config.version, source: source, skipped: DefaultsSkippedVersionStore())
        store = config.store
    }

    /// 必须更新才能继续使用
    var required: VersionPolicy? { update?.advice == .required ? update?.policy : nil }
    /// 可以更新，也可以先不更新
    var optional: VersionPolicy? { update?.advice == .optional ? update?.policy : nil }

    /// 去哪里更新。服务端给的地址只接受 https
    var address: URL {
        guard let url = update?.policy.url.flatMap(URL.init(string:)), url.scheme == "https" else { return store }
        return url
    }

    /// 启动和回到前台时调用，6 小时内不重复查
    func check() async {
        if let checkedAt, Date.now.timeIntervalSince(checkedAt) < 6 * 60 * 60 { return }
        let found = try? await checker.check()
        // 没查完就退到后台，下次再查
        guard !Task.isCancelled else { return }
        checkedAt = .now
        if let found { update = found }
    }

    func later() { update = nil }

    func skip() {
        if let update { checker.skip(update: update) }
        update = nil
    }
}
