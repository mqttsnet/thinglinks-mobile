import SwiftUI

/// 短提示。不挡住操作，读屏会读出来。用 `.toast` 显示
public struct TLToast: View {
    private let text: String

    public init(_ text: String) {
        self.text = text
    }

    public var body: some View {
        Text(text)
            .font(.subheadline.weight(.medium))
            .foregroundStyle(Color.surfaceCard)
            .multilineTextAlignment(.center)
            .padding(.horizontal, TLSize.space5)
            .padding(.vertical, TLSize.space3)
            .background(Color.textPrimary.opacity(0.9), in: .rect(cornerRadius: TLSize.radiusXl, style: .continuous))
            .padding(.horizontal, TLSize.space4)
            .allowsHitTesting(false)
            // 出现时会主动读一次，不用再被找到
            .accessibilityHidden(true)
    }
}

private struct ToastPresenter: ViewModifier {
    @Binding var text: String?
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        content
            .overlay(alignment: .bottom) {
                if let text {
                    TLToast(text)
                        // 避开标签栏和底部的主要操作
                        .padding(.bottom, TLSize.space8 * 3)
                        .transition(reduceMotion ? .opacity : .opacity.combined(with: .move(edge: .bottom)))
                }
            }
            .animation(TLMotion.control, value: text)
            // 成功和说明原因都用它，不能一律按成功震动
            .sensoryFeedback(.selection, trigger: text) { _, text in text != nil }
            .task(id: text) {
                guard let text else { return }
                AccessibilityNotification.Announcement(text).post()
                try? await Task.sleep(for: .seconds(2))
                if !Task.isCancelled { self.text = nil }
            }
    }
}

public extension View {
    /// 显示短提示，两秒后自动消失
    func toast(_ text: Binding<String?>) -> some View { modifier(ToastPresenter(text: text)) }
}

private struct Samples: View {
    var body: some View {
        Color.surfacePage.toast(.constant("已切换到“青禾农业”"))
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
