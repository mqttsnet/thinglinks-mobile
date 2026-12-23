import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 生成邀请二维码。打开页面时不自动生成，否则会在服务端留下没用的邀请
struct SpaceInviteScreen: View {
    let space: SpaceDetail

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.dynamicTypeSize) private var typeSize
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
        .alert("space.invite.revoke.confirm", isPresented: $revoking) {
            Button("common.cancel", role: .cancel) {}
            Button("space.invite.revoke", role: .destructive) {
                Task { if await model.revoke(app.client) { navigator.toast = String(localized: "space.invite.revoked") } }
            }
        }
        .spaceAlerts(model.space)
    }

    private var options: some View {
        TLCard {
            VStack(alignment: .leading, spacing: TLSize.space4) {
                option("space.invite.role") {
                    Picker("space.invite.role", selection: admin) {
                        Text(SpaceRole.member.title).tag(false)
                        if assignAdmin != .hidden { Text(SpaceRole.admin.title).tag(true) }
                    }
                }
                option("space.invite.expire") {
                    Picker("space.invite.expire", selection: $model.minutes) {
                        Text("space.invite.expire.minutes30").tag(30)
                        Text("space.invite.expire.hours2").tag(120)
                        Text("space.invite.expire.hours24").tag(1440)
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(TLSize.space4)
        }
    }

    private func option(_ title: LocalizedStringKey, @ViewBuilder picker: () -> some View) -> some View {
        VStack(alignment: .leading, spacing: TLSize.space2) {
            Text(title).font(.subheadline).foregroundStyle(.labelSecondary).accessibilityHidden(true)
            // 分段控件的文字不随系统字号变大
            if typeSize.isAccessibilitySize { picker().pickerStyle(.menu) } else { picker().pickerStyle(.segmented) }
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
        app.access?.check(action: .assignAdmin, role: space.role) ?? .hidden
    }

    /// 角色不够时保留“管理员”选项，选了只说明原因
    private var admin: Binding<Bool> {
        Binding { model.admin } set: { value in
            if value, let reason = assignAdmin.reason { model.space.deny(reason) } else { model.admin = value }
        }
    }
}
