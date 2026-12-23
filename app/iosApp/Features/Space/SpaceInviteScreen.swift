import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct SpaceInviteScreen: View {
    let id: String
    /// 我在这个空间的角色
    let role: SpaceRole

    @Environment(AppModel.self) private var app
    @State private var model = SpaceInviteModel()
    @State private var copied = false

    var body: some View {
        ListScaffold {
            Section {
                Picker("space.invite.role", selection: admin) {
                    Text(SpaceRole.member.title).tag(false)
                    if assignAdmin != .hidden { Text(SpaceRole.admin.title).tag(true) }
                }
                Picker("space.invite.expire", selection: $model.minutes) {
                    Text("space.invite.expire.minutes30").tag(Int32(30))
                    Text("space.invite.expire.hours2").tag(Int32(120))
                    Text("space.invite.expire.hours24").tag(Int32(1440))
                }
            }
            if let invitation = model.invitation {
                result(invitation)
            } else {
                TLButton(String(localized: "space.invite.create"), loading: model.submit.running, fullWidth: true) {
                    Task { await model.create(app.client, id: id) }
                }
                .listRowInsets(EdgeInsets())
                .plainListRow()
            }
        }
        .disabled(model.submit.running)
        .navigationTitle("space.invite.title")
        .navigationBarTitleDisplayMode(.inline)
        .messageAlert(Bindable(model.submit).message)
    }

    private func result(_ invitation: SpaceInvitation) -> some View {
        Section {
            Text(invitation.token)
                .font(.title3.monospaced())
                .textSelection(.enabled)
            Button(copied ? "common.copied" : "common.copy") {
                UIPasteboard.general.string = invitation.token
                copied = true
            }
            .sensoryFeedback(.success, trigger: copied) { _, copied in copied }
        } header: {
            Text("space.invite.code")
        } footer: {
            Text("space.invite.hint \(invitation.expireTime)")
        }
        .task(id: copied) {
            guard copied else { return }
            AccessibilityNotification.Announcement(String(localized: "common.copied")).post()
            try? await Task.sleep(for: .seconds(2))
            copied = false
        }
    }

    private var assignAdmin: Permission {
        app.access?.check(action: .assignAdmin, role: role) ?? .hidden
    }

    /// 角色不够时保留“管理员”选项，选了只说明原因
    private var admin: Binding<Bool> {
        Binding { model.admin } set: { value in
            if value, let reason = assignAdmin.reason { model.submit.message = reason } else { model.admin = value }
        }
    }
}

#Preview {
    NavigationHost { SpaceInviteScreen(id: "1", role: .owner) }.environment(AppModel())
}
