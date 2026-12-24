import DesignSystem
import SwiftUI

/// 第一次打开，或者协议有新版本时，同意后才能使用
struct PrivacyScreen: View {
    /// 协议地址，没有配置时为 nil
    let terms: URL?
    let policy: URL?
    let agree: () -> Void
    @Environment(\.openURL) private var openURL
    @State private var declined = false
    @State private var message: String?

    var body: some View {
        AccountScaffold(illustration: .signIn, title: "privacy.title", message: Text("privacy.message")) {
            VStack(spacing: 0) {
                TLListRow(String(localized: "privacy.terms"), press: { open(terms) })
                TLListRow(String(localized: "privacy.policy"), press: { open(policy) })
            }
            // 列表行自带页边距，抵消后和上面的文字对齐
            .padding(.horizontal, -TLSize.space4)
            VStack(spacing: TLSize.space3) {
                TLButton(String(localized: "privacy.agree"), fullWidth: true, press: agree)
                if declined {
                    Text("privacy.declined").font(.subheadline).foregroundStyle(Color.textSecondary).frame(minHeight: 48)
                } else {
                    TLButton(String(localized: "privacy.decline"), variant: .secondary, fullWidth: true, press: decline)
                }
            }
        }
        .dialog(message: $message)
    }

    private func open(_ url: URL?) {
        if let url { openURL(url) } else { message = String(localized: "privacy.missing") }
    }

    private func decline() {
        declined = true
        AccessibilityNotification.Announcement(String(localized: "privacy.declined")).post()
    }
}

#Preview { PrivacyScreen(terms: nil, policy: nil) {} }
#Preview("深色") { PrivacyScreen(terms: nil, policy: nil) {}.preferredColorScheme(.dark) }
