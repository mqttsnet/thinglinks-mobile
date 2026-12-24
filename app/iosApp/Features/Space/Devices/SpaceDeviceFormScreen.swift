import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 修改设备在空间里的名称和房间，弹出显示。两项一起提交
struct SpaceDeviceFormScreen: View {
    let space: SpaceDetail
    let device: SpaceDevice

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.dismiss) private var dismiss
    @State private var model: SpaceModel
    @State private var alias: String
    @State private var room: String?

    init(space: SpaceDetail, device: SpaceDevice) {
        self.space = space
        self.device = device
        _model = State(initialValue: SpaceModel(id: space.id))
        _alias = State(initialValue: device.deviceAlias ?? "")
        _room = State(initialValue: Self.room(of: device, in: space))
    }

    var body: some View {
        ScreenScaffold(title: "space.device.edit") {
            VStack(alignment: .leading, spacing: TLSize.space2) {
                TLTextField(
                    String(localized: "space.device.alias"),
                    text: $alias,
                    placeholder: device.deviceName ?? device.deviceIdentification,
                    maxLength: 50
                )
                Text("space.device.alias.hint").font(.footnote).foregroundStyle(Color.textSecondary)
            }
            SectionHeader("space.device.room")
            TLCard {
                option(nil, title: String(localized: "space.device.room.none"))
                ForEach(space.rooms, id: \.id) { option($0.id, title: $0.roomName) }
            }
        }
        .toolbar { SaveButton(running: model.submit.running, save: save) }
        .interactiveDismissDisabled(model.submit.running)
        .unsaved(alias != (device.deviceAlias ?? "") || room != Self.room(of: device, in: space))
        .spaceAlerts(model)
    }

    /// 房间可能已经删除，按不分配处理
    private static func room(of device: SpaceDevice, in space: SpaceDetail) -> String? {
        space.rooms.first { $0.id == device.roomId }?.id
    }

    private func option(_ id: String?, title: String) -> some View {
        Button { room = id } label: {
            TLListRow(title, trailing: {
                if room == id { TLIcon.check.image.resizable().frame(width: 20, height: 20).foregroundStyle(.labelBrand).accessibilityHidden(true) }
            })
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(room == id ? .isSelected : [])
    }

    private func save() {
        Task {
            let done = await model.perform(app.client) {
                try await app.client.spaces.updateDevice(id: space.id, device: device.deviceIdentification, alias: alias, roomId: room)
            }
            guard done else { return }
            navigator.toast = String(localized: "common.saved")
            dismiss()
        }
    }
}
