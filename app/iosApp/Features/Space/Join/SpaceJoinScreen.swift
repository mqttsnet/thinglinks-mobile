import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 手动输入邀请码。粘贴二维码的内容也可以，按扫码处理
struct SpaceJoinScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var text = ""

    var body: some View {
        ScreenScaffold(title: "space.join.title") {
            TLCard {
                VStack(spacing: TLSize.space5) {
                    TLTextField(String(localized: "space.invite.code"), text: $text, placeholder: String(localized: "space.join.placeholder"))
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                    TLButton(String(localized: "space.join.next"), loading: app.opener.running, fullWidth: true, press: next)
                        .disabled(token.isEmpty)
                }
                .padding(TLSize.space4)
            }
        }
    }

    private var token: String { text.trimmingCharacters(in: .whitespacesAndNewlines) }

    private func next() {
        if let target = OpenTargetCompanion.shared.parse(text: token) {
            app.client.pending.offer(target: target)
        } else {
            // 只有邀请码时不知道是哪家企业的，当作当前企业的
            navigator.path.append(.invitation(token: token))
        }
    }
}

#Preview {
    NavigationHost { SpaceJoinScreen() }.environment(AppModel())
}
