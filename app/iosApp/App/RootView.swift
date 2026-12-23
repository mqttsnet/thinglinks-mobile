import DesignSystem
import SwiftUI

struct RootView: View {
    private enum Tab { case home, device, alarm, me }
    @State private var tab = Tab.home

    var body: some View {
        TabView(selection: $tab) {
            HomeScreen().tabItem { label("tab.home", .home) }.tag(Tab.home)
            DeviceListScreen().tabItem { label("tab.device", .devices) }.tag(Tab.device)
            AlarmListScreen().tabItem { label("tab.alarm", .bell) }.tag(Tab.alarm)
            MeScreen().tabItem { label("tab.me", .user) }.tag(Tab.me)
        }
    }

    private func label(_ title: LocalizedStringKey, _ icon: TLIcon) -> some View {
        Label { Text(title) } icon: { icon.image }
    }
}
