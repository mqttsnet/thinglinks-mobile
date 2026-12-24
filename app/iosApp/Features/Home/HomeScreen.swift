import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 首页，一次显示一个空间
struct HomeScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(HomeSpace.self) private var homeSpace
    @State private var model = HomeModel()
    @State private var denied: String?

    var body: some View {
        content
            .toolbarTitleMenu { spaceMenu }
            .toolbar { HomeAddMenu(canCreate: app.access?.has(resource: .spaceAdd) == true) }
            .reloads(load)
            // 从菜单、空间详情或加入空间时换了空间
            .onChange(of: homeSpace.id) { _, id in
                if id != model.spaceId { Task { await model.show(app.client, space: id, withFavorites: hasFavorites) } }
            }
            .dialog(message: $model.gone, confirm: { Task { await load() } })
            .dialog(message: $denied)
    }

    @ViewBuilder
    private var content: some View {
        if case let .loaded(spaces) = model.spaces, spaces.isEmpty {
            GuideScaffold(illustration: .spaceEmpty, title: "home.empty.title", message: "home.empty.message", options: guides)
                .navigationTitle("tab.home")
                .navigationBarTitleDisplayMode(.inline)
        } else {
            ScreenScaffold(title: Text(model.title ?? String(localized: "tab.home"))) {
                LoadStateView(model.spaces, retry: { Task { await load() } }) { _ in
                    LoadStateView(model.detail, retry: { Task { await load() } }) { space in
                        if space.devices.isEmpty { noDevice(space) } else { HomeOverview(devices: space.devices) }
                    }
                    if hasFavorites, !hidesFavorites {
                        HomeFavorites(state: model.favorites, retry: { Task { await model.loadFavorites(app.client) } }, edit: edit, open: open)
                    }
                }
            }
        }
    }

    @ViewBuilder
    private var spaceMenu: some View {
        if case let .loaded(spaces) = model.spaces, !spaces.isEmpty {
            Picker("home.switchSpace", selection: Binding { homeSpace.id ?? "" } set: { homeSpace.show($0) }) {
                ForEach(spaces, id: \.id) { Text($0.spaceName).tag($0.id) }
            }
            .pickerStyle(.inline)
        }
        if app.access?.has(resource: .space) == true {
            Button { navigator.path.append(.spaces) } label: {
                Label { Text("home.manageSpaces") } icon: { TLIcon.layers.image }
            }
        }
        Button { navigator.path.append(.tenants) } label: {
            Label { Text("home.switchTenant") } icon: { TLIcon.building.image }
        }
    }

    private func noDevice(_ space: SpaceDetail) -> some View {
        TLCard(tone: .tint) {
            VStack(spacing: TLSize.space4) {
                TLIllustration.spaceReady.image.resizable().scaledToFit().frame(maxWidth: 288)
                Text("home.device.empty").font(.headline)
                let bind = app.access?.check(action: .bindDevice, role: space.role) ?? .hidden
                if bind != .hidden {
                    TLButton(String(localized: "space.bind.title")) {
                        bind.run(deny: { denied = $0 }) { navigator.path.append(.bindDevices(space: space.id)) }
                    }
                }
            }
            .padding(TLSize.space5)
        }
    }

    private var guides: [GuideOption] {
        var options = [
            GuideOption(icon: .scan, title: "tenant.none.scan", detail: "home.empty.scan.detail") { navigator.path.append(.scan) },
            GuideOption(icon: .key, title: "space.join.title", detail: "home.empty.join.detail") { navigator.path.append(.joinSpace) },
        ]
        if app.access?.has(resource: .spaceAdd) == true {
            options.insert(GuideOption(icon: .plus, title: "space.create.title", detail: "home.empty.create.detail") { navigator.sheet = .createSpace }, at: 0)
        }
        return options
    }

    private var hasFavorites: Bool { app.access?.has(resource: .home) == true }

    /// 空间里没有设备时，只提示怎么放设备进来
    private var hidesFavorites: Bool {
        switch model.detail {
        case .loading: true
        case let .loaded(space): space.devices.isEmpty
        case .failed: false
        }
    }

    private func edit() {
        if let space = model.spaceId { navigator.sheet = .editFavorites(space: space) }
    }

    private func open(_ device: SpaceDevice) {
        if let space = model.spaceId { navigator.path.append(.device(space: space, id: device.deviceIdentification)) }
    }

    private func load() async {
        await model.load(app.client, home: homeSpace, withFavorites: hasFavorites)
    }
}
