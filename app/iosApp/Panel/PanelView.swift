import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 设备面板，按配置把组件排成两列。放在页面的滚动区域里使用
struct PanelView: View {
    let items: [PanelItem]
    /// `服务编码.属性编码` → 物模型属性
    let properties: [String: Property]
    /// `服务编码.属性编码` → 最新的值，没有的键表示没有数据
    let values: [String: String]
    /// 有没有权限控制，设备离线时也传 false
    let controllable: Bool
    /// 等多久没有回应算超时
    let timeout: Duration
    var registry = PanelRegistry.standard
    /// 下发命令，设备执行完再返回，失败时抛出错误。命令和参数的写法见 `PanelContext.send`
    let send: @MainActor (_ command: String, _ params: [String: String]) async throws -> Void
    @State private var commands = PanelCommands()
    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        let layout = Panels.shared.layout(items: items, supported: registry.types, properties: properties)
        VStack(spacing: TLSize.space3) {
            ForEach(layout.rows, id: \.key) { row in
                columns { ForEach(row.items, id: \.id) { registry.view(context($0)).frame(maxHeight: .infinity) } }
                    // 同一行的卡片一样高
                    .fixedSize(horizontal: false, vertical: true)
            }
            if !layout.outdated.isEmpty {
                Text("panel.outdated \(layout.outdated.count)")
                    .font(.footnote)
                    .foregroundStyle(Color.textSecondary)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
            }
        }
        .onChange(of: values) { old, new in commands.reported(new.keys.filter { old[$0] != new[$0] }) }
    }

    /// 辅助功能的大字号改成一列
    private var columns: AnyLayout {
        typeSize.isAccessibilitySize ? AnyLayout(VStackLayout(spacing: TLSize.space3)) : AnyLayout(HStackLayout(spacing: TLSize.space3))
    }

    private func context(_ item: PanelItem) -> PanelContext {
        PanelContext(item: item, properties: properties, values: values, controllable: controllable, states: commands.states) { command, params in
            commands.run(command, timeout: timeout) { try await send(command, params) }
        }
    }
}

extension PanelRow {
    fileprivate var key: String { items.map(\.id).joined(separator: "/") }
}
