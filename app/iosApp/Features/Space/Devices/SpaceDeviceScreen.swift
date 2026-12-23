import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 空间里的一台设备：基本信息和管理操作。不显示设备数据
struct SpaceDeviceScreen: View {
    let id: String

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.dismiss) private var dismiss
    @State private var model: SpaceDeviceModel
    @State private var unbinding = false

    init(space: String, id: String) {
        self.id = id
        _model = State(initialValue: SpaceDeviceModel(space: space, id: id))
    }

    var body: some View {
        ScreenScaffold(title: "space.device.title") {
            LoadStateView(model.space.detail, retry: { Task { await load() } }) { space in
                if let device = model.device {
                    SpaceDeviceInfo(device: device, gateway: gatewayName(of: device, in: space)) {
                        UIPasteboard.general.string = id
                        navigator.toast = String(localized: "common.copied")
                    }
                    actions(device, in: space)
                    if device.isGateway, canSeeDevices { children(of: space) }
                } else {
                    TLStateView(.empty, title: String(localized: "space.device.gone"))
                }
            }
        }
        .disabled(model.space.submit.running)
        .reloads(load)
        .alert(unbindTitle, isPresented: $unbinding) {
            Button("common.cancel", role: .cancel) {}
            Button("space.device.unbind", role: .destructive) {
                Task { if await model.unbind(app.client) { dismiss() } }
            }
        }
        .spaceAlerts(model.space)
    }

    @ViewBuilder
    private func actions(_ device: SpaceDevice, in space: SpaceDetail) -> some View {
        let edit = check(.edit, space)
        let unbind = device.followsGateway ? Permission.hidden : check(.unbindDevice, space)
        if edit != .hidden || unbind != .hidden || canFavorite {
            TLCard {
                PermissionButton(permission: edit, deny: model.space.deny) { navigator.sheet = .editDevice(space: space, device: device) } label: {
                    ActionRow(icon: .edit, title: "space.device.edit")
                }
                if canFavorite { favorite }
                PermissionButton(permission: unbind, deny: model.space.deny) { unbinding = true } label: {
                    ActionRow(icon: .trash, title: "space.device.unbind", destructive: true)
                }
            }
            .buttonStyle(.plain)
        }
        if device.followsGateway {
            TLCard(tone: .tint) {
                Text("space.device.followsGateway")
                    .font(.subheadline)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(TLSize.space4)
            }
        }
    }

    private var favorite: some View {
        LoadStateView(model.favorites, style: .section, retry: { Task { await model.loadFavorites(app.client) } }) { favorites in
            let added = favorites.contains(id)
            Button {
                Task { if await model.toggleFavorite(app.client) { navigator.toast = String(localized: "common.saved") } }
            } label: {
                ActionRow(icon: added ? .starFill : .star, title: added ? "favorite.remove" : "favorite.add")
            }
        }
    }

    @ViewBuilder
    private func children(of space: SpaceDetail) -> some View {
        SectionHeader("space.device.children")
        LoadStateView(model.children, style: .section, retry: { Task { await model.loadChildren(app.client) } }) { devices in
            if devices.isEmpty { TLCard { TLStateView(.empty, title: String(localized: "space.device.children.empty")) } }
            LazyVStack(spacing: TLSize.space2) {
                ForEach(devices, id: \.deviceIdentification) { device in
                    DeviceCard(device) { navigator.path.append(.device(space: space.id, id: device.deviceIdentification)) }
                }
            }
        }
    }

    private var unbindTitle: LocalizedStringKey {
        model.device?.isGateway == true ? "space.device.unbind.confirmGateway" : "space.device.unbind.confirm"
    }

    /// 网关不在这个空间里时只有标识
    private func gatewayName(of device: SpaceDevice, in space: SpaceDetail) -> String? {
        device.gatewayIdentification.map { gateway in
            space.devices.first { $0.deviceIdentification == gateway }?.displayName ?? gateway
        }
    }

    private var canFavorite: Bool { app.access?.has(resource: .home) == true }

    /// 子设备接口归在“设备”功能下
    private var canSeeDevices: Bool { app.access?.has(resource: .device) == true }

    private func check(_ action: SpaceAction, _ space: SpaceDetail) -> Permission {
        app.access?.check(action: action, role: space.role) ?? .hidden
    }

    private func load() async {
        await model.load(app.client, withFavorites: canFavorite, withChildren: canSeeDevices)
    }
}
