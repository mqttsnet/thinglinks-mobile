import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 一个房间里的设备
struct RoomDevicesScreen: View {
    let id: String

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model: SpaceModel

    init(space: String, id: String) {
        self.id = id
        _model = State(initialValue: SpaceModel(id: space))
    }

    var body: some View {
        ScreenScaffold(title: Text(model.space?.rooms.first { $0.id == id }?.roomName ?? String(localized: "space.device.room"))) {
            LoadStateView(model.detail, retry: { Task { await model.load(app.client) } }) { space in
                let devices = space.devices.filter { $0.roomId == id }
                if devices.isEmpty { TLStateView(.empty, title: String(localized: "room.devices.empty")) }
                LazyVStack(spacing: TLSize.space2) {
                    ForEach(devices, id: \.deviceIdentification) { device in
                        DeviceCard(device) { navigator.path.append(.device(space: space.id, id: device.deviceIdentification)) }
                    }
                }
            }
        }
        .reloads { await model.load(app.client) }
        .spaceAlerts(model)
    }
}
