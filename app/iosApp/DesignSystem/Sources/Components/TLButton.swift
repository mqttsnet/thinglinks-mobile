import SwiftUI

public struct TLButton: View {
    public enum Variant: Sendable { case primary, secondary, danger }

    private let text: String
    private let icon: TLIcon?
    private let variant: Variant
    private let loading: Bool
    private let fullWidth: Bool
    private let press: () -> Void
    @Environment(\.cardTone) private var cardTone
    @Environment(\.buttonFillsHeight) private var fillsHeight
    @ScaledMetric(relativeTo: .headline) private var iconSize = 18

    /// - Parameters:
    ///   - icon: 文字前面的图标，加载中时换成进度
    ///   - fullWidth: 撑满可用宽度，用于页面的主要操作
    public init(_ text: String, icon: TLIcon? = nil, variant: Variant = .primary, loading: Bool = false, fullWidth: Bool = false, press: @escaping () -> Void) {
        self.text = text
        self.icon = icon
        self.variant = variant
        self.loading = loading
        self.fullWidth = fullWidth
        self.press = press
    }

    public var body: some View {
        Button(action: press) {
            HStack(spacing: TLSize.space2) {
                if loading {
                    ProgressView().tint(foreground)
                } else if let icon {
                    icon.image.resizable().frame(width: iconSize, height: iconSize).accessibilityHidden(true)
                }
                Text(text).font(.headline).multilineTextAlignment(.center)
            }
            .padding(.horizontal, TLSize.space5)
            .padding(.vertical, TLSize.space3)
            .frame(maxWidth: fullWidth ? .infinity : nil, minHeight: 48, maxHeight: fillsHeight ? .infinity : nil)
            .foregroundStyle(foreground)
            .background(background, in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
        }
        .buttonStyle(PressScaleStyle())
        .disabled(loading)
    }

    private var foreground: Color {
        if cardTone == .hero { return variant == .primary ? .heroEnd : .brandOn }
        return switch variant {
        case .primary: .brandOn
        case .secondary: .brand
        case .danger: .dangerText
        }
    }

    private var background: Color {
        if cardTone == .hero { return variant == .primary ? .brandOn : .black.opacity(0.16) }
        return switch variant {
        case .primary: .brandFill
        case .secondary: .brandSoft
        case .danger: .dangerSoft
        }
    }
}

private struct PressScaleStyle: ButtonStyle {
    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed && !reduceMotion ? 0.97 : 1)
            .opacity(isEnabled ? 1 : 0.4)
            .animation(TLMotion.control, value: configuration.isPressed)
    }
}

#Preview {
    VStack {
        TLButton("保存") {}
        TLButton("取消", variant: .secondary) {}
        TLButton("邀请成员", icon: .lock) {}
        TLButton("删除", variant: .danger) {}
        TLButton("保存中", loading: true) {}
        TLButton("不可用") {}.disabled(true)
        TLButton("登录", fullWidth: true) {}
    }
}
