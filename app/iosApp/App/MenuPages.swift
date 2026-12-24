import DesignSystem
import Foundation
@preconcurrency import Shared

/// 平台登记的菜单打开哪个页面。新增页面只在这里加一行，标签栏和“我的”都由菜单生成
@MainActor
enum MenuPages {
    struct Page {
        let route: Route
        let icon: TLIcon
        let title: String.LocalizationValue
    }

    static let all: [AppResource: Page] = [
        .home: Page(route: .home, icon: .home, title: "tab.home"),
        .device: Page(route: .devices, icon: .devices, title: "tab.device"),
        .alarm: Page(route: .alarms, icon: .bell, title: "tab.alarm"),
        .space: Page(route: .spaces, icon: .layers, title: "me.spaces"),
    ]
}

/// 界面上的一个菜单。管理员改过的名称和图标优先，没有改过时用自带的
struct MenuItem: Identifiable {
    enum Target {
        case page(Route)
        case link(URL)
    }

    let id: String
    let title: String
    let icon: TLIcon
    let target: Target

    var isLink: Bool { if case .link = target { true } else { false } }

    /// 没有登记页面，或者网址写错时返回 nil，不显示点了没有反应的菜单
    @MainActor
    init?(_ menu: Shared.Menu) {
        let page = menu.resource.flatMap { MenuPages.all[$0] }
        if let page {
            target = .page(page.route)
        } else if let link = menu.link.flatMap({ URL(string: $0) }) {
            target = .link(link)
        } else {
            return nil
        }
        id = menu.code
        title = menu.title ?? page.map { String(localized: $0.title) } ?? menu.code
        // 平台上可以填任意图标名称，这里没有的用自带的
        icon = menu.icon.flatMap(TLIcon.init(rawValue:)) ?? page?.icon ?? .link
    }
}
