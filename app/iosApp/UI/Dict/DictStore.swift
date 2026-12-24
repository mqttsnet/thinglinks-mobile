import DesignSystem
import Foundation
import Observation
@preconcurrency import Shared

/// 当前企业取过的字典，由 `DictTag` 和 `DictPicker` 使用。
/// 列表里几十行用同一种字典时只取一次，滚动出来的行也不会先显示原值再变成名称
@MainActor
@Observable
final class DictStore {
    private var states: [String: LoadState<[DictItem]>] = [:]
    @ObservationIgnored private var running: [String: Task<Void, Never>] = [:]
    private let fetch: (String) async throws -> [DictItem]

    init(fetch: @escaping (String) async throws -> [DictItem]) {
        self.fetch = fetch
    }

    func state(_ type: String) -> LoadState<[DictItem]> {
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

extension DictItem {
    /// 当前语言的名称
    var text: String { text(language: AppLanguage.current.code) }

    var tag: TLTag.Tone {
        switch tone {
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
    /// 预览用。`level` 有 3 个启用的，`many` 的选项超过 4 个，其他的取不到
    static let preview = DictStore { type in
        func item(_ key: String, _ name: String, _ color: String? = nil, enabled: Bool = true) -> DictItem {
            DictItem(key: key, name: name, translations: nil, cssClass: color, state: KotlinBoolean(bool: enabled))
        }
        switch type {
        case "level": return [item("1", "提示", "blue"), item("2", "一般", "orange"), item("3", "严重", "red"), item("0", "已废弃的等级", enabled: false)]
        case "many": return (1...9).map { item("\($0)", "第 \($0) 种处理方式", enabled: $0 != 2) }
        default: throw URLError(.notConnectedToInternet)
        }
    }
}
#endif
