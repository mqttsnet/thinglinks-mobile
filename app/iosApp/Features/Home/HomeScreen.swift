import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 首页，一次显示一个空间
struct HomeScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(HomeSpace.self) private var homeSpace
    @Environment(\.access) private var access
    @State private var model = HomeModel()

    var body: some View {
        content
            .toolbarTitleMenu { spaceMenu }
            .toolbar { HomeAddMenu() }
            .reloads(load)
            // 从菜单、空间详情或加入空间时换了空间
            .onChange(of: homeSpace.id) { _, id in
                if id != model.spaceId { Task { await model.show(app.client, space: id) } }
            }
            .dialog(message: $model.gone, confirm: { Task { await load() } })
    }

    @ViewBuilder
    private var content: some View {
        if case let .loaded(spaces) = model.spaces, spaces.isEmpty {
            GuideScaffold(illustration: .spaceEmpty, title: "home.empty.title", message: "home.empty.message", options: guides)
                .navigationTitle(app.title(of: .home))
                .navigationBarTitleDisplayMode(.inline)
        } else {
            ScreenScaffold(title: Text(model.title ?? app.title(of: .home))) {
                LoadStateView(model.spaces, retry: { Task { await load() } }) { _ in
                    LoadStateView(model.detail, retry: { Task { await load() } }) { space in
                        if space.devices.isEmpty { noDevice(space) } else { HomeOverview(devices: space.devices) }
                    }
                    if !hidesFavorites {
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
        Guarded(.space) {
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
                Guarded(.bindDevice, as: space.role) { navigator.path.append(.bindDevices(space: space.id)) } content: { locked, press in
                    TLButton(String(localized: "space.bind.title"), icon: locked ? .lock : nil, press: press)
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
        if access.has(.spaceAdd) {
            options.insert(GuideOption(icon: .plus, title: "space.create.title", detail: "home.empty.create.detail") { navigator.sheet = .createSpace }, at: 0)
        }
        return options
    }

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
        await model.load(app.client, home: homeSpace)
    }
}
