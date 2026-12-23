import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct SpaceMembersScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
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
                if check(.manageMembers, space) == .granted {
                    PendingInvitations(state: invitations, retry: { Task { await loadInvitations() } }) { revoking = $0 }
                }
                RoleGuide()
            }
        } bottom: {
            if let space = model.space, case let invite = check(.manageMembers, space), invite != .hidden {
                TLButton(String(localized: "space.invite.title"), fullWidth: true) {
                    invite.run(deny: model.deny) { navigator.path.append(.inviteToSpace(space)) }
                }
            }
        }
        .disabled(model.submit.running)
        .reloads(load)
        .alert(
            removing.map { String(localized: "space.member.remove.confirm \($0.displayName)") } ?? "",
            isPresented: Binding { removing != nil } set: { if !$0 { removing = nil } },
            presenting: removing
        ) { member in
            Button("common.cancel", role: .cancel) {}
            Button("space.member.remove", role: .destructive) {
                change { try await app.client.spaces.removeMember(id: model.id, userId: member.userId) }
            }
        }
        .alert(
            "space.invite.revoke.confirm",
            isPresented: Binding { revoking != nil } set: { if !$0 { revoking = nil } },
            presenting: revoking
        ) { invitation in
            Button("common.cancel", role: .cancel) {}
            Button("space.invite.revoke", role: .destructive) { revoke(invitation) }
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
        let assign = app.access?.checkMember(action: .assignAdmin, role: space.role, target: member.role) ?? .hidden
        let manage = app.access?.checkMember(action: .manageMembers, role: space.role, target: member.role) ?? .hidden
        if assign != .hidden || manage != .hidden {
            Menu {
                let isAdmin = member.role == .admin
                PermissionButton(permission: assign, deny: model.deny) {
                    change { try await app.client.spaces.setAdmin(id: model.id, userId: member.userId, admin: !isAdmin) }
                } label: {
                    Text(isAdmin ? "space.member.unsetAdmin" : "space.member.setAdmin")
                }
                PermissionButton(permission: manage, role: .destructive, deny: model.deny) { removing = member } label: {
                    Text("space.member.remove")
                }
            } label: {
                Label { Text("space.member.actions \(member.displayName)") } icon: { TLIcon.more.image }
                    .labelStyle(.iconOnly)
                    .frame(width: 44, height: 44)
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
        if let space = model.space, check(.manageMembers, space) == .granted { await loadInvitations() }
    }

    private func loadInvitations() async {
        invitations.restart()
        let state = await LoadState.result {
            try await model.result(of: { try await app.client.spaces.invitations(id: model.id) })
        }
        if let state { invitations = state }
    }

    private func check(_ action: SpaceAction, _ space: SpaceDetail) -> Permission {
        app.access?.check(action: action, role: space.role) ?? .hidden
    }
}
