import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 生成邀请二维码。打开页面时不自动生成，否则会在服务端留下没用的邀请
struct SpaceInviteScreen: View {
    let space: SpaceDetail

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.access) private var access
    @State private var model: SpaceInviteModel
    @State private var revoking = false

    init(space: SpaceDetail) {
        self.space = space
        _model = State(initialValue: SpaceInviteModel(space: space.id))
    }

    var body: some View {
        ScreenScaffold(title: "space.invite.title") {
            if let ticket = model.ticket {
                InvitationCard(space: space.spaceName, role: model.admin ? .admin : .member, ticket: ticket, again: create, copy: { copy(ticket) }) {
                    revoking = true
                }
            }
            options
            if model.ticket == nil {
                TLButton(String(localized: "space.invite.create"), loading: model.space.submit.running, fullWidth: true, press: create)
            }
        }
        .disabled(model.space.submit.running)
        .dialog($revoking) {
            TLDialog(String(localized: "space.invite.revoke.confirm"), actions: [.init(String(localized: "space.invite.revoke"), destructive: true) {
                Task { if await model.revoke(app.client) { navigator.toast = String(localized: "space.invite.revoked") } }
            }])
        }
        .spaceAlerts(model.space)
    }

    private var options: some View {
        TLCard {
            VStack(alignment: .leading, spacing: TLSize.space4) {
                option(String(localized: "space.invite.role"), selection: admin, [
                    (false, SpaceRole.member.title),
                ] + (assignAdmin == .hidden ? [] : [(true, SpaceRole.admin.title)]))
                option(String(localized: "space.invite.expire"), selection: $model.minutes, [
                    (30, String(localized: "space.invite.expire.minutes30")),
                    (120, String(localized: "space.invite.expire.hours2")),
                    (1440, String(localized: "space.invite.expire.hours24")),
                ])
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(TLSize.space4)
        }
    }

    private func option<Value: Hashable>(_ title: String, selection: Binding<Value>, _ options: [(value: Value, text: String)]) -> some View {
        VStack(alignment: .leading, spacing: TLSize.space2) {
            Text(title).font(.subheadline).foregroundStyle(.labelSecondary).accessibilityHidden(true)
            TLSegmented(title, options: options, selection: selection)
        }
    }

    private func create() {
        Task { await model.create(app.client) }
    }

    private func copy(_ ticket: InvitationTicket) {
        UIPasteboard.general.string = ticket.invitation.token
        navigator.toast = String(localized: "common.copied")
    }

    private var assignAdmin: Permission {
        access.check(.assignAdmin, as: space.role)
    }

    /// 角色不够时保留“管理员”选项，选了只说明原因
    private var admin: Binding<Bool> {
        Binding { model.admin } set: { value in
            if value, let reason = assignAdmin.reason { navigator.toast = reason } else { model.admin = value }
        }
    }
}
