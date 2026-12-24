import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 版本太旧，更新前不能使用
struct UpdateScreen: View {
    let policy: VersionPolicy
    let update: () -> Void

    var body: some View {
        AccountScaffold(illustration: .signIn, title: "update.title \(policy.latest)", message: Text("update.required")) {
            if let notes = policy.notes { Text(notes).font(.subheadline).foregroundStyle(Color.textPrimary) }
            TLButton(String(localized: "update.action"), fullWidth: true, press: update)
        }
    }
}

#Preview {
    UpdateScreen(policy: VersionPolicy(latest: "1.3.0", minimum: "1.2.0", notes: "修复了无法登录的问题", url: nil)) {}
}
