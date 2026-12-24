import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 开关。下发后先显示新的位置，失败或超时再弹回
struct TLPanelSwitch: View {
    let context: PanelContext
    /// 已经下发、设备还没有上报新值
    @State private var target: Bool?
    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        TLCard {
            VStack(alignment: .leading, spacing: TLSize.space2) {
                if stacked {
                    PanelTitle(context: context)
                    control
                } else {
                    HStack(spacing: TLSize.space3) {
                        PanelTitle(context: context).frame(maxWidth: .infinity, alignment: .leading)
                        control
                    }
                }
                PanelFeedback(state: context.state())
                if switchValues != nil, isOn == nil, target == nil, context.state() == nil { noValue }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .padding(TLSize.space4)
        }
        .onChange(of: context.value()) { target = nil }
        .onChange(of: context.state()) { _, state in
            if state == .failed || state == .timeout { withAnimation(TLMotion.control) { target = nil } }
        }
    }

    @ViewBuilder
    private var control: some View {
        if switchValues != nil {
            // 没有数据时也能操作，第一次是打开：有的属性只能写，一直不会上报
            TLSwitch(
                context.title,
                isOn: Binding {
                    target ?? isOn ?? false
                } set: {
                    set($0)
                }, waiting: context.state() == .waiting
            )
            .disabled(context.readOnly)
        } else {
            noValue
        }
    }

    private var noValue: some View {
        Text("panel.noValue").foregroundStyle(.labelTertiary)
    }

    /// 半宽的卡片和大字号放不下一行
    private var stacked: Bool { context.item.size == .small || typeSize.isAccessibilitySize }

    /// 看不出哪个取值是打开时为 nil，这时不能操作
    private var switchValues: SwitchValues? { context.property()?.switchValues }

    /// 设备上报的状态，没有数据或者不是这两个取值时为 nil
    private var isOn: Bool? { switchValues?.isOn(value: context.value())?.boolValue }

    private func set(_ isOn: Bool) {
        guard let command = context.item.bind["value"], let property = context.property(), let values = switchValues else { return }
        target = isOn
        context.send(command, [property.propertyCode: isOn ? values.on : values.off])
    }
}
