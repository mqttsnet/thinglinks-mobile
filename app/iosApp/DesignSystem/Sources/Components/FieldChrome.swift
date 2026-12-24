import SwiftUI

/// 输入框共用的外观：背景、边框和错误提示
struct FieldChrome: ViewModifier {
    let error: String?
    let focused: Bool

    func body(content: Content) -> some View {
        VStack(alignment: .leading, spacing: TLSize.space2) {
            content
                .foregroundStyle(Color.textPrimary)
                .padding(.horizontal, TLSize.space4)
                .padding(.vertical, TLSize.space3)
                .frame(minHeight: 52)
                .background(Color.surfaceCard, in: shape)
                .overlay { shape.strokeBorder(border, lineWidth: error != nil || focused ? 1.5 : 1) }
            if let error {
                Label { Text(error) } icon: {
                    TLIcon.alert.image.resizable().frame(width: 16, height: 16).accessibilityHidden(true)
                }
                .labelStyle(.titleAndIcon)
                .font(.footnote)
                .foregroundStyle(Color.dangerText)
            }
        }
        .onChange(of: error) { _, error in
            if let error { AccessibilityNotification.Announcement(error).post() }
        }
    }

    private var shape: RoundedRectangle { RoundedRectangle(cornerRadius: TLSize.radiusM, style: .continuous) }

    private var border: Color {
        if error != nil { .dangerText } else if focused { .brand } else { .border }
    }
}

/// 占位文字。系统自带的放不下时会截断，这里缩小到放得下。读屏另外用名称和提示说明，不读它
struct FieldPlaceholder: ViewModifier {
    let text: Text
    let visible: Bool
    let alignment: Alignment

    func body(content: Content) -> some View {
        content.overlay(alignment: alignment) {
            if visible {
                text.foregroundStyle(Color.textTertiary).lineLimit(1).minimumScaleFactor(0.4).allowsHitTesting(false).accessibilityHidden(true)
            }
        }
    }
}
