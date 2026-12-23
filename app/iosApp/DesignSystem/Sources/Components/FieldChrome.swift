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
