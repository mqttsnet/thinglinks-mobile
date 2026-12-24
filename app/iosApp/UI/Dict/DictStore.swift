import DesignSystem
import Foundation
import Observation
@preconcurrency import Shared

/// 字典的一项
struct DictOption {
    let key: String
    var tone = TLTag.Tone.neutral
    /// 停用的不能再选，但旧数据里还会出现
    var enabled = true
    /// 名称，用到时才按界面语言取，切换语言后不用重新请求
    let name: (_ language: AppLanguage) -> String

    var text: String { name(.current) }
}

/// 当前企业取过的字典，由 `DictTag` 和 `DictPicker` 使用。
/// 列表里几十行用同一种字典时只取一次，滚动出来的行也不会先显示原值再变成名称
@MainActor
@Observable
final class DictStore {
    private var states: [String: LoadState<[DictOption]>] = [:]
    @ObservationIgnored private var running: [String: Task<Void, Never>] = [:]
    private let fetch: (String) async throws -> [DictOption]

    init(fetch: @escaping (String) async throws -> [DictOption]) {
        self.fetch = fetch
    }

    convenience init(_ dicts: DictRepository) {
        self.init { type in try await dicts.items(type: type).map(DictOption.init) }
    }

    func state(_ type: String) -> LoadState<[DictOption]> {
        states[type] ?? .loading
    }

    /// 每次出现都可以调用，共享逻辑里半小时内取过的不会再请求
    func load(_ type: String) async {
        let task = running[type] ?? Task { await reload(type) }
        running[type] = task
        // 行被滚走时不取消，别的行还在等
        await task.value
    }

    /// 网络恢复后调用，把没取到的再取一次
    func retry() async {
        for case let (type, .failed) in states { await load(type) }
    }

    private func reload(_ type: String) async {
        states[type]?.restart()
        if let state = await LoadState.result(of: { try await fetch(type) }) { states[type] = state }
        running[type] = nil
    }
}

private extension DictOption {
    init(_ item: DictItem) {
        self.init(key: item.key, tone: item.tone.tag, enabled: item.enabled) { item.text(language: $0.code) }
    }
}

private extension DictTone {
    var tag: TLTag.Tone {
        switch self {
        case .normal: .neutral
        case .brand: .brand
        case .ok: .ok
        case .warn: .warn
        case .danger: .danger
        }
    }
}

#if DEBUG
extension DictStore {
    /// 预览用。`none` 取不到，`many` 的选项超过 4 个
    static let preview = DictStore { type in
        switch type {
        case "level":
            [
                DictOption(key: "1", tone: .brand) { $0 == .english ? "Notice" : "提示" },
                DictOption(key: "2", tone: .warn) { $0 == .english ? "Minor" : "一般" },
                DictOption(key: "3", tone: .danger) { $0 == .english ? "Critical" : "严重" },
                DictOption(key: "0", enabled: false) { _ in "已废弃的等级" },
            ]
        case "many": (1...9).map { number in DictOption(key: "\(number)", enabled: number != 2) { _ in "第 \(number) 种处理方式" } }
        default: throw URLError(.notConnectedToInternet)
        }
    }
}
#endif
