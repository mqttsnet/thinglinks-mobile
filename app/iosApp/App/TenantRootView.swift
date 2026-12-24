import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 已进入企业：先取得权限和菜单，再按平台的配置显示标签
struct TenantRootView: View {
    @Environment(AppModel.self) private var app
    @State private var homeSpace: HomeSpace
    @State private var dicts: DictStore
    /// 放在这里而不是标签里：刚进企业时标签可能重建，要打开的页面不能丢
    @State private var tabs = TabsModel()

    /// “我的”不由平台配置：切换企业和退出登录在这里，不受权限限制
    private static let me = "me"

    init(tenant: String, client: ThingLinks) {
        _homeSpace = State(initialValue: HomeSpace(tenant: tenant))
        _dicts = State(initialValue: DictStore { try await client.dicts.items(type: $0) })
    }

    var body: some View {
        content
            .environment(homeSpace)
            .environment(dicts)
            .environment(\.access, app.access)
            .onChange(of: app.network.recoveries) { Task { await dicts.retry() } }
    }

    @ViewBuilder
    private var content: some View {
        switch onEnum(of: app.accessState) {
        case .loading:
            TLStateView(.loading)
                .frame(maxHeight: .infinity)
                .background(Color.surfacePage)
        case let .failed(state):
            NavigationHost {
                AccessFailedScreen(error: state.error)
            }
        case let .ready(state):
            // 切换语言时重建页面，正在看的标签和打开的页面不变
            tabView(state.menus.tabs.compactMap(MenuItem.init)).id(app.language.current)
        }
    }

    private func tabView(_ menus: [MenuItem]) -> some View {
        let ids = menus.map(\.id) + [Self.me]
        return TabView(selection: Binding { tabs.current(in: ids) } set: { tabs.select($0) }) {
            ForEach(menus) { menu in
                if case let .page(route) = menu.target {
                    tab(menu.id, title: menu.title, icon: menu.icon) { route.screen }
                }
            }
            tab(Self.me, title: String(localized: "tab.me"), icon: .user) { MeScreen() }
                .toolbar(menus.isEmpty ? .hidden : .automatic, for: .tabBar)
        }
        .onChange(of: ids, initial: true) { tabs.settle(ids) }
        .onChange(of: app.opener.openings, initial: true) {
            // 权限刚取到时，标签和要打开的目标会一起变
            tabs.settle(ids)
            app.opener.open { tabs.open($0) }
        }
    }

    private func tab(_ id: String, title: String, icon: TLIcon, @ViewBuilder screen: () -> some View) -> some View {
        NavigationHost(navigator: tabs.navigator(for: id), root: screen)
            .tabItem { Label { Text(title) } icon: { icon.image } }
            .tag(id)
    }
}
