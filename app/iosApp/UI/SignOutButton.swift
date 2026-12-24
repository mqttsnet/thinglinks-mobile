import DesignSystem
import SwiftUI

/// 退出登录，点击后先确认
struct SignOutButton: View {
    let signOut: () async -> Void
    @State private var confirming = false
    @State private var running = false

    var body: some View {
        Button { confirming = true } label: {
            TLCard {
                HStack(spacing: TLSize.space2) {
                    Text("auth.signOut").foregroundStyle(Color.dangerText)
                    if running { ProgressView() }
                }
                .frame(maxWidth: .infinity, minHeight: 52)
            }
        }
        .buttonStyle(.plain)
        .disabled(running)
        .dialog($confirming) {
            TLDialog(String(localized: "auth.signOut.confirm"), actions: [.init(String(localized: "auth.signOut"), destructive: true) {
                Task {
                    running = true
                    await signOut()
                    running = false
                }
            }])
        }
    }
}

#Preview {
    SignOutButton {}.padding().background(Color.surfacePage)
}
