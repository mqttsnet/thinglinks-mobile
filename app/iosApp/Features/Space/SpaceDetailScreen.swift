import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct SpaceDetailScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(HomeSpace.self) private var homeSpace
    @State private var model: SpaceModel
    @State private var exit: SpaceExit?

    init(id: String) {
        _model = State(initialValue: SpaceModel(id: id))
    }

    var body: some View {
        ScreenScaffold(title: Text(model.space?.spaceName ?? String(localized: "space.list.title"))) {
            LoadStateView(model.detail, retry: load) { space in
                SpaceHeader(space: space, onHome: homeSpace.id == space.id, showOnHome: app.hasHome ? { homeSpace.show(space.id) } : nil)
                members(space)
                rooms(space)
                devices(space)
            }
        }
        .disabled(model.submit.running)
        .toolbar {
            if let space = model.space {
                SpaceMenu(role: space.role, edit: { navigator.sheet = .editSpace(space) }, transfer: { navigator.path.append(.transferSpace(id: space.id)) }) { exit = $0 }
            }
        }
        .reloads { await model.load(app.client) }
        .dialog($exit) { exit in
            TLDialog(exit.confirmation, actions: [.init(exit.title, destructive: true) { confirm(exit) }])
        }
        .spaceAlerts(model)
    }

    // MARK: 分区

    @ViewBuilder
    private func members(_ space: SpaceDetail) -> some View {
        SectionHeader("space.detail.members")
        SpaceMembersCard(members: space.members) { navigator.path.append(.members(space: space.id)) } action: {
            Guarded(.manageMembers, as: space.role) { navigator.path.append(.inviteToSpace(space)) } content: { locked, press in
                Button(action: press) { GuardedText("space.invite.action", locked: locked) }.buttonStyle(.chip)
            }
        }
    }

    @ViewBuilder
    private func rooms(_ space: SpaceDetail) -> some View {
        SectionHeader("space.detail.rooms") {
            Guarded(.edit, as: space.role) { navigator.path.append(.rooms(space: space.id)) } content: { locked, press in
                Button(action: press) { GuardedText("room.manage", locked: locked).frame(minHeight: 44).contentShape(.rect) }
            }
        }
        if space.rooms.isEmpty {
            TLCard {
                Text("room.empty")
                    .font(.subheadline)
                    .foregroundStyle(.labelSecondary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(TLSize.space4)
            }
        } else {
            TileGrid {
                ForEach(space.rooms, id: \.id) { room in
                    RoomTile(name: room.roomName, devices: space.devices.filter { $0.roomId == room.id }) {
                        navigator.path.append(.room(space: space.id, id: room.id))
                    }
                }
            }
        }
    }

    @ViewBuilder
    private func devices(_ space: SpaceDetail) -> some View {
        SectionHeader("space.detail.devices") {
            Guarded(.bindDevice, as: space.role) { navigator.path.append(.bindDevices(space: space.id)) } content: { locked, press in
                Button(action: press) { GuardedText("space.bind.title", locked: locked).frame(minHeight: 44).contentShape(.rect) }
            }
        }
        if space.devices.isEmpty {
            TLCard { TLStateView(.empty, title: String(localized: "space.detail.devices.empty")) }
        }
        // 设备可能有几百台，只创建看得到的
        LazyVStack(alignment: .leading, spacing: TLSize.space2) {
            ForEach(DeviceGroup.group(space.devices, by: space.rooms)) { group in
                Text(group.room?.roomName ?? String(localized: "space.detail.unassigned"))
                    .font(.footnote)
                    .foregroundStyle(Color.textSecondary)
                    .accessibilityAddTraits(.isHeader)
                    .padding(.horizontal, TLSize.space1)
                    .padding(.top, TLSize.space1)
                ForEach(group.devices, id: \.deviceIdentification) { device in
                    DeviceCard(device) { navigator.path.append(.device(space: space.id, id: device.deviceIdentification)) }
                }
            }
        }
    }

    // MARK: 操作

    private func confirm(_ exit: SpaceExit) {
        Task {
            let done = await model.perform(app.client) {
                switch exit {
                case .leave: try await app.client.spaces.leave(id: model.id)
                case .delete: try await app.client.spaces.delete(id: model.id)
                }
            }
            if done { navigator.leaveSpace() }
        }
    }

    private func load() {
        Task { await model.load(app.client) }
    }
}
