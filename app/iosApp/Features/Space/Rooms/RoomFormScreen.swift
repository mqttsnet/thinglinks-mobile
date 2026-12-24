import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 新建和重命名房间共用，弹出显示
struct RoomFormScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(\.dismiss) private var dismiss
    @State private var model: SpaceModel
    @State private var name: String
    @State private var error: String?
    private let room: SpaceRoom?

    /// - Parameter room: 要重命名的房间，nil 表示新建
    init(space: String, room: SpaceRoom?) {
        self.room = room
        _model = State(initialValue: SpaceModel(id: space))
        _name = State(initialValue: room?.roomName ?? "")
    }

    var body: some View {
        ScreenScaffold(title: room == nil ? "room.create" : "room.rename") {
            TLTextField(String(localized: "room.name"), text: $name, error: error, maxLength: 50)
                .onChange(of: name) { error = nil }
        }
        .toolbar { SaveButton(running: model.submit.running, save: save) }
        .interactiveDismissDisabled(model.submit.running)
        .unsaved(name != (room?.roomName ?? ""))
        .spaceAlerts(model)
    }

    private func save() {
        guard !name.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            error = String(localized: "room.name.required")
            return
        }
        Task {
            let done = await model.perform(app.client) {
                if let room {
                    try await app.client.spaces.renameRoom(id: model.id, roomId: room.id, name: name)
                } else {
                    _ = try await app.client.spaces.createRoom(id: model.id, name: name)
                }
            }
            if done { dismiss() }
        }
    }
}
