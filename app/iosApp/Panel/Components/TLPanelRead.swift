import DesignSystem
import SwiftUI

/// 数值卡，显示任意一个属性的当前值
struct TLPanelRead: View {
    let context: PanelContext

    var body: some View {
        TLCard {
            VStack(alignment: .leading, spacing: TLSize.space1) {
                PanelTitle(context: context).font(.footnote).foregroundStyle(.labelSecondary)
                value
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .padding(TLSize.space4)
        }
        .accessibilityElement(children: .combine)
    }

    @ViewBuilder
    private var value: some View {
        let font: Font = context.item.size == .large ? .largeTitle : .title2
        if let value = context.value() {
            HStack(alignment: .firstTextBaseline, spacing: 3) {
                Text(value).font(font.bold().monospacedDigit())
                if let unit = context.property()?.unit, !unit.isEmpty { Text(unit).font(.footnote).foregroundStyle(.labelSecondary) }
            }
        } else {
            Text("panel.noValue").font(font.bold()).foregroundStyle(.labelTertiary)
        }
    }
}
