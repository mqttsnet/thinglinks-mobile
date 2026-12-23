import DesignSystem
import SwiftUI

private struct Toast: ViewModifier {
    @Binding var message: String?
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        content
            .overlay(alignment: .bottom) {
                if let message {
                    Text(message)
                        .font(.subheadline.weight(.medium))
                        .foregroundStyle(Color.surfaceCard)
                        .padding(.horizontal, TLSize.space5)
                        .padding(.vertical, TLSize.space3)
                        .background(Color.textPrimary.opacity(0.9), in: .capsule)
                        .padding(.horizontal, TLSize.space4)
                        .padding(.bottom, TLSize.space8 * 3)
                        .allowsHitTesting(false)
                        .accessibilityHidden(true)
                        .transition(reduceMotion ? .opacity : .opacity.combined(with: .move(edge: .bottom)))
                }
            }
            .animation(TLMotion.control, value: message)
            .sensoryFeedback(.success, trigger: message) { _, message in message != nil }
            .task(id: message) {
                guard let message else { return }
                AccessibilityNotification.Announcement(message).post()
                try? await Task.sleep(for: .seconds(2))
                if !Task.isCancelled { self.message = nil }
            }
    }
}

extension View {
    /// 操作成功后的短提示，两秒后自动消失
    func toast(_ message: Binding<String?>) -> some View { modifier(Toast(message: message)) }
}

#Preview {
    Color.surfacePage.toast(.constant("已保存"))
}
