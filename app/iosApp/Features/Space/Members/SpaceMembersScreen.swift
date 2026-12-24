import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct SpaceMembersScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.access) private var access
    @State private var model: SpaceModel
    @State private var invitations: LoadState<[SpaceInvitationRecord]> = .loading
    @State private var removing: SpaceMember?
    @State private var revoking: SpaceInvitationRecord?

    init(space: String) {
        _model = State(initialValue: SpaceModel(id: space))
    }

    var body: some View {
        ScreenScaffold(title: "space.detail.members") {
            LoadStateView(model.detail, retry: { Task { await load() } }) { space in
                members(space)
                if canManage(space) {
                    PendingInvitations(state: invitations, retry: { Task { await loadInvitations() } }) { revoking = $0 }
                }
                RoleGuide()
            }
        } bottom: {
            if let space = model.space {
                Guarded(.manageMembers, as: space.role) { navigator.path.append(.inviteToSpace(space)) } content: { locked, press in
                    TLButton(String(localized: "space.invite.title"), icon: locked ? .lock : nil, fullWidth: true, press: press)
                }
            }
        }
        .disabled(model.submit.running)
        .reloads(load)
        .dialog($removing) { member in
            TLDialog(String(localized: "space.member.remove.confirm \(member.displayName)"), actions: [
                .init(String(localized: "space.member.remove"), destructive: true) {
                    change { try await app.client.spaces.removeMember(id: model.id, userId: member.userId) }
                },
            ])
        }
        .dialog($revoking) { invitation in
            TLDialog(String(localized: "space.invite.revoke.confirm"), actions: [
                .init(String(localized: "space.invite.revoke"), destructive: true) { revoke(invitation) },
            ])
        }
        .spaceAlerts(model)
    }

    private func members(_ space: SpaceDetail) -> some View {
        TLCard {
            ForEach(space.members, id: \.userId) { member in
                MemberRow(name: member.displayName, role: member.role, isMe: member.userId == model.userId) {
                    if member.userId != model.userId { menu(member, in: space) }
                }
            }
        }
    }

    @ViewBuilder
    private func menu(_ member: SpaceMember, in space: SpaceDetail) -> some View {
        if [SpaceAction.assignAdmin, .manageMembers].contains(where: { access.checkMember($0, as: space.role, to: member.role) != .hidden }) {
            Menu {
                let isAdmin = member.role == .admin
                item(.assignAdmin, isAdmin ? "space.member.unsetAdmin" : "space.member.setAdmin", as: space.role, to: member.role) {
                    change { try await app.client.spaces.setAdmin(id: model.id, userId: member.userId, admin: !isAdmin) }
                }
                item(.manageMembers, "space.member.remove", role: .destructive, as: space.role, to: member.role) { removing = member }
            } label: {
                Label { Text("space.member.actions \(member.displayName)") } icon: { TLIcon.more.image }
                    .labelStyle(.iconOnly)
                    .frame(width: 44, height: 44)
            }
        }
    }

    private func item(
        _ action: SpaceAction,
        _ title: LocalizedStringKey,
        role destructive: ButtonRole? = nil,
        as role: SpaceRole,
        to target: SpaceRole,
        perform: @escaping () -> Void
    ) -> some View {
        Guarded(action, as: role, to: target, perform: perform) { locked, press in
            Button(role: locked ? nil : destructive, action: press) {
                Text(title)
                if locked { TLIcon.lock.image }
            }
        }
    }

    // MARK: 操作

    private func change(_ work: @escaping @MainActor () async throws -> Void) {
        Task { if await model.perform(app.client, work) { await model.load(app.client, withUser: true) } }
    }

    private func revoke(_ invitation: SpaceInvitationRecord) {
        Task {
            guard await model.perform(app.client, { try await app.client.spaces.revokeInvitation(id: model.id, invitationId: invitation.id) }) else { return }
            navigator.toast = String(localized: "space.invite.revoked")
            await loadInvitations()
        }
    }

    private func load() async {
        await model.load(app.client, withUser: true)
        if let space = model.space, canManage(space) { await loadInvitations() }
    }

    private func loadInvitations() async {
        invitations.restart()
        let state = await LoadState.result {
            try await model.result(of: { try await app.client.spaces.invitations(id: model.id) })
        }
        if let state { invitations = state }
    }

    private func canManage(_ space: SpaceDetail) -> Bool {
        access.check(.manageMembers, as: space.role) == .granted
    }
}
