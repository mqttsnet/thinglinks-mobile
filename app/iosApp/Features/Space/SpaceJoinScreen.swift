import DesignSystem
import SwiftUI

/// 用邀请码加入当前企业里的空间，成功后打开这个空间
struct SpaceJoinScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model = SpaceJoinModel()

    var body: some View {
        ScreenScaffold(title: "space.join.title") {
            VStack(spacing: TLSize.space5) {
                TLTextField(String(localized: "space.invite.code"), text: $model.token, placeholder: String(localized: "space.join.placeholder"))
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                TLButton(String(localized: "space.join.action"), loading: model.submit.running, fullWidth: true) {
                    Task {
                        guard let space = await model.join(app.client) else { return }
                        navigator.sheet = nil
                        navigator.path = [.space(id: space)]
                    }
                }
                .disabled(!model.canSubmit)
            }
        }
        .interactiveDismissDisabled(model.submit.running)
        .messageAlert(Bindable(model.submit).message)
    }
}

#Preview {
    NavigationHost { SpaceJoinScreen() }.environment(AppModel())
}
