import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 新建、改名、删除房间，拖动调整顺序
struct RoomManageScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model: SpaceModel
    /// 拖动后先按新的顺序显示，保存失败时恢复
    @State private var rooms: [SpaceRoom] = []
    @State private var deleting: SpaceRoom?

    init(space: String) {
        _model = State(initialValue: SpaceModel(id: space))
    }

    var body: some View {
        ListScaffold {
            LoadStateView(model.detail, retry: { Task { await load() } }) { space in
                if rooms.isEmpty {
                    TLStateView(.empty, title: String(localized: "room.empty")).plainListRow()
                } else {
                    Section { ForEach(rooms, id: \.id) { row($0, in: space) }.onMove(perform: move) }
                }
            }
        }
        // 一直显示拖动手柄
        .environment(\.editMode, .constant(.active))
        .disabled(model.submit.running)
        .navigationTitle("room.manage.title")
        .toolbar {
            Button { navigator.sheet = .createRoom(space: model.id) } label: {
                Label { Text("room.create") } icon: { TLIcon.plus.image }
            }
        }
        .reloads(load)
        .alert(
            deleting.map(confirmation) ?? "",
            isPresented: Binding { deleting != nil } set: { if !$0 { deleting = nil } },
            presenting: deleting
        ) { room in
            Button("common.cancel", role: .cancel) {}
            Button("common.delete", role: .destructive) {
                Task { if await model.perform(app.client, { try await app.client.spaces.deleteRoom(id: model.id, roomId: room.id) }) { await load() } }
            }
        }
        .spaceAlerts(model)
    }

    private func row(_ room: SpaceRoom, in space: SpaceDetail) -> some View {
        HStack(spacing: TLSize.space3) {
            VStack(alignment: .leading, spacing: 2) {
                Text(room.roomName)
                let devices = space.devices.filter { $0.roomId == room.id }
                Text(devices.isEmpty ? "room.devices.empty" : "room.devices \(devices.count) \(devices.onlineCount)")
                    .font(.footnote)
                    .foregroundStyle(Color.textSecondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityElement(children: .combine)
            Menu {
                Button { navigator.sheet = .renameRoom(space: model.id, room: room) } label: {
                    Label { Text("room.rename") } icon: { TLIcon.edit.image }
                }
                Button(role: .destructive) { deleting = room } label: {
                    Label { Text("room.delete") } icon: { TLIcon.trash.image }
                }
            } label: {
                Label { Text("room.actions \(room.roomName)") } icon: { TLIcon.more.image }
                    .labelStyle(.iconOnly)
                    .frame(width: 44, height: 44)
            }
        }
    }

    private func confirmation(_ room: SpaceRoom) -> String {
        let count = model.space?.devices.count { $0.roomId == room.id } ?? 0
        return count > 0
            ? String(localized: "room.delete.confirmWithDevices \(room.roomName) \(count)")
            : String(localized: "room.delete.confirm \(room.roomName)")
    }

    private func move(from source: IndexSet, to offset: Int) {
        guard let from = source.first else { return }
        let old = rooms
        let target = Reorder.index(from: from, to: offset)
        guard target != from else { return }
        rooms = Reorder.moving(old, from: from, to: target)
        Task {
            let done = await model.perform(app.client) {
                try await app.client.spaces.moveRoom(id: model.id, roomId: old[from].id, index: Int32(target))
            }
            if !done { rooms = old }
        }
    }

    private func load() async {
        await model.load(app.client)
        if let space = model.space { rooms = space.rooms }
    }
}
