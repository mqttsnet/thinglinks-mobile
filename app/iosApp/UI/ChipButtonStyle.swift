import DesignSystem
import SwiftUI

/// 卡片里的小按钮。外观比点击区域小，点击区域仍有 44
struct ChipButtonStyle: ButtonStyle {
    @Environment(\.isEnabled) private var isEnabled

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.subheadline.weight(.medium))
            .foregroundStyle(Color.brand)
            .padding(.horizontal, TLSize.space3)
            .padding(.vertical, 6)
            .background(Color.brandSoft, in: .capsule)
            .opacity(configuration.isPressed || !isEnabled ? 0.5 : 1)
            .frame(minWidth: 44, minHeight: 44)
            .contentShape(.rect)
    }
}

extension ButtonStyle where Self == ChipButtonStyle {
    static var chip: Self { Self() }
}

#Preview {
    TLCard {
        HStack {
            Button("绑定") {}
            Button("绑定") {}.disabled(true)
        }
        .buttonStyle(.chip)
    }
}
