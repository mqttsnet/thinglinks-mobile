@preconcurrency import Shared
import SwiftUI

/// 按类型登记面板组件。新增组件在这里登记，应用也可以登记自己的：
/// `PanelRegistry.standard.register("my-chart") { MyChart(context: $0) }`
@MainActor
final class PanelRegistry {
    static let standard: PanelRegistry = {
        let registry = PanelRegistry()
        registry.register("read") { TLPanelRead(context: $0) }
        registry.register("switch") { TLPanelSwitch(context: $0) }
        registry.register("section") { TLPanelSection(context: $0) }
        return registry
    }()

    private var builders: [String: (PanelContext) -> AnyView] = [:]

    var types: Set<String> { Set(builders.keys) }

    /// 同一个类型只有第一次登记有效，避免不小心换掉已有的组件
    func register(_ type: String, @ViewBuilder content: @escaping (PanelContext) -> some View) {
        guard builders[type] == nil else {
            Log.shared.warn(tag: "panel", message: "重复登记：\(type)", error: nil)
            return
        }
        builders[type] = { AnyView(content($0)) }
    }

    func view(_ context: PanelContext) -> AnyView? {
        builders[context.item.type]?(context)
    }
}
