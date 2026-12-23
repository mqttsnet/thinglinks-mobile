import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 已进入企业：先取得权限，再显示有权限的标签
struct TenantRootView: View {
    @Environment(AppModel.self) private var app
    @State private var selection = Tab.home

    var body: some View {
        switch onEnum(of: app.accessState) {
        case .loading:
            TLStateView(.loading)
                .frame(maxHeight: .infinity)
                .background(Color.surfacePage)
        case let .failed(state):
            NavigationHost {
                NoAccessScreen(kind: state.error.stateKind, message: state.error.message, actionLabel: String(localized: "common.retry"))
            }
        case let .ready(state):
            let tabs = Tab.allCases.filter { $0.visible(state.access) }
            if tabs.isEmpty {
                NavigationHost {
                    NoAccessScreen(
                        kind: .forbidden,
                        title: String(localized: "access.empty.title"),
                        message: String(localized: "access.empty.message"),
                        actionLabel: String(localized: "common.refresh")
                    )
                }
            } else {
                tabView(tabs)
            }
        }
    }

    private func tabView(_ tabs: [Tab]) -> some View {
        // 管理员收回权限后，选中的标签可能已经不在了
        let selected = Binding { tabs.contains(selection) ? selection : tabs[0] } set: { selection = $0 }
        return TabView(selection: selected) {
            ForEach(tabs, id: \.self) { tab in
                NavigationHost { tab.screen }
                    .toolbar(tabs.count > 1 ? .automatic : .hidden, for: .tabBar)
                    .tabItem { Label { Text(tab.title) } icon: { tab.icon.image } }
                    .tag(tab)
            }
        }
    }
}

private enum Tab: CaseIterable {
    case home, device, alarm, me

    func visible(_ access: Access) -> Bool {
        switch self {
        // 空间列表和详情也在首页
        case .home: access.has(resource: .home) || access.has(resource: .space)
        case .device: access.has(resource: .device)
        case .alarm: access.has(resource: .alarm)
        case .me: access.has(resource: .mine)
        }
    }

    var title: LocalizedStringKey {
        switch self {
        case .home: "tab.home"
        case .device: "tab.device"
        case .alarm: "tab.alarm"
        case .me: "tab.me"
        }
    }

    var icon: TLIcon {
        switch self {
        case .home: .home
        case .device: .devices
        case .alarm: .bell
        case .me: .user
        }
    }

    @MainActor @ViewBuilder
    var screen: some View {
        switch self {
        case .home: HomeScreen()
        case .device: DeviceListScreen()
        case .alarm: AlarmListScreen()
        case .me: MeScreen()
        }
    }
}
