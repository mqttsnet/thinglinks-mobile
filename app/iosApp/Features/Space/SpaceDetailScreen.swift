import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct SpaceDetailScreen: View {
    private enum Confirmation: Identifiable {
        case remove(SpaceMember), leave, delete

        var id: String {
            switch self {
            case let .remove(member): member.userId
            case .leave: "leave"
            case .delete: "delete"
            }
        }
    }

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.dismiss) private var dismiss
    @State private var model: SpaceDetailModel
    @State private var confirmation: Confirmation?

    init(id: String) {
        _model = State(initialValue: SpaceDetailModel(id: id))
    }

    var body: some View {
        ListScaffold {
            LoadStateView(model.content, retry: load) { content in
                header(content.space)
                devices(content.space)
                members(content)
                exits(content.space)
            }
        }
        .disabled(model.submit.running)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if let space {
                PermissionButton(permission: check(.edit, space), deny: deny) { navigator.sheet = .editSpace(space) } label: {
                    Text("space.edit.title")
                }
            }
        }
        // 从邀请页返回时也会重新执行
        .task { await model.load(app.client) }
        .refreshable { await model.load(app.client) }
        .onChange(of: navigator.sheet) { _, sheet in
            if sheet == nil { load() }
        }
        .alert(confirmationTitle, isPresented: Binding { confirmation != nil } set: { if !$0 { confirmation = nil } }, presenting: confirmation) { confirmation in
            Button("common.cancel", role: .cancel) {}
            Button("common.confirm", role: .destructive) { confirm(confirmation) }
        }
        .messageAlert(Bindable(model.submit).message)
        .messageAlert($model.gone, onConfirm: { dismiss() })
    }

    private var space: SpaceDetail? {
        if case let .loaded(content) = model.content { content.space } else { nil }
    }

    // MARK: 分区

    private func header(_ space: SpaceDetail) -> some View {
        VStack(alignment: .leading, spacing: TLSize.space1) {
            Text(space.spaceName).font(.title2.bold()).accessibilityAddTraits(.isHeader)
            if let address = space.fullName, !address.isEmpty {
                Text(address).font(.subheadline).foregroundStyle(Color.textSecondary)
            }
        }
        .plainListRow()
    }

    private func devices(_ space: SpaceDetail) -> some View {
        Section("space.detail.devices") {
            if space.devices.isEmpty {
                Text("space.detail.devices.empty").foregroundStyle(Color.textSecondary)
            }
            ForEach(space.devices, id: \.deviceIdentification) { device in
                DeviceCard(name: device.deviceName ?? device.deviceIdentification, product: device.productName, status: device.connectStatus)
                    .listRowInsets(EdgeInsets())
            }
        }
    }

    private func members(_ content: SpaceDetailModel.Content) -> some View {
        Section("space.detail.members") {
            ForEach(content.space.members, id: \.userId) { member in
                MemberRow(name: member.displayName, role: member.role) {
                    if member.userId != content.userId { menu(member, in: content.space) }
                }
            }
            PermissionButton(permission: check(.manageMembers, content.space), deny: deny) {
                navigator.path.append(.inviteToSpace(id: content.space.id, role: content.space.role))
            } label: {
                Text("space.invite.title")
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
                PermissionButton(permission: assign, deny: deny) {
                    Task { await model.setAdmin(app.client, member: member, admin: !isAdmin) }
                } label: {
                    Text(isAdmin ? "space.member.unsetAdmin" : "space.member.setAdmin")
                }
                PermissionButton(permission: manage, role: .destructive, deny: deny) { confirmation = .remove(member) } label: {
                    Text("space.member.remove")
                }
            } label: {
                Label { Text("space.member.actions \(member.displayName)") } icon: { TLIcon.more.image }
                    .labelStyle(.iconOnly)
                    .frame(width: 44, height: 44)
            }
        }
    }

    private func exits(_ space: SpaceDetail) -> some View {
        Section {
            PermissionButton(permission: check(.leave, space), role: .destructive, deny: deny) { confirmation = .leave } label: {
                Text("space.leave")
            }
            PermissionButton(permission: check(.delete, space), role: .destructive, deny: deny) { confirmation = .delete } label: {
                Text("space.delete")
            }
        }
    }

    // MARK: 操作

    private var confirmationTitle: String {
        switch confirmation {
        case let .remove(member): String(localized: "space.member.remove.confirm \(member.displayName)")
        case .leave: String(localized: "space.leave.confirm")
        case .delete: String(localized: "space.delete.confirm")
        case nil: ""
        }
    }

    private func confirm(_ confirmation: Confirmation) {
        Task {
            switch confirmation {
            case let .remove(member): await model.remove(app.client, member: member)
            case .leave: if await model.leave(app.client) { dismiss() }
            case .delete: if await model.delete(app.client) { dismiss() }
            }
        }
    }

    private func check(_ action: SpaceAction, _ space: SpaceDetail) -> Permission {
        app.access?.check(action: action, role: space.role) ?? .hidden
    }

    private func deny(_ reason: String) {
        model.submit.message = reason
    }

    private func load() {
        Task { await model.load(app.client) }
    }
}

private extension SpaceMember {
    /// 没有设置昵称时用编号区分
    var displayName: String { nickName ?? userId }
}
