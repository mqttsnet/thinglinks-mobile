import DesignSystem
import SwiftUI

/// 名称和值，后面可以放一个操作，例如复制
struct InfoRow<Action: View>: View {
    let title: LocalizedStringKey
    let value: String
    let action: Action
    @Environment(\.dynamicTypeSize) private var typeSize

    init(_ title: LocalizedStringKey, value: String, @ViewBuilder action: () -> Action = { EmptyView() }) {
        self.title = title
        self.value = value
        self.action = action()
    }

    var body: some View {
        HStack(spacing: TLSize.space2) {
            AdaptiveStack(spacing: TLSize.space2) {
                Text(title).foregroundStyle(.labelSecondary)
                Text(value)
                    .foregroundStyle(.labelPrimary)
                    .textSelection(.enabled)
                    .multilineTextAlignment(typeSize.isAccessibilitySize ? .leading : .trailing)
                    .frame(maxWidth: .infinity, alignment: typeSize.isAccessibilitySize ? .leading : .trailing)
            }
            .accessibilityElement(children: .combine)
            action
        }
        .font(.subheadline)
        .padding(.horizontal, TLSize.space4)
        .padding(.vertical, TLSize.space2)
        .frame(minHeight: 44)
    }
}

#Preview {
    TLCard {
        InfoRow("space.device.product", value: "温湿度传感器")
        InfoRow("space.device.identification", value: "dev-1") { Button("common.copy") {} }
    }
}
