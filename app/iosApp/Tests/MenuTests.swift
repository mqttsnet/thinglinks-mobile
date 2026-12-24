import DesignSystem
import Foundation
@preconcurrency import Shared
import Testing

@testable import ThingLinks

@Suite("平台菜单", .serialized)
@MainActor
struct MenuTests {
    init() { TLLanguage.code = "zh-Hans" }

    @Test("管理员改过的名称和图标优先")
    func renamed() throws {
        let item = try #require(MenuItem(menu(.device, title: "我的设备", icon: "chip")))
        #expect(item.title == "我的设备")
        #expect(item.icon == .chip)
    }

    @Test("没有改过，或者没有这个图标时，用自带的")
    func defaults() throws {
        let item = try #require(MenuItem(menu(.device, icon: "ant-design:home-outlined")))
        #expect(item.title == "设备")
        #expect(item.icon == .devices)
        #expect(!item.isLink)
    }

    @Test("链接菜单打开网址")
    func link() throws {
        let item = try #require(MenuItem(Menu(code: "help", resource: nil, title: "帮助", icon: nil, link: "https://example.com/help")))
        guard case .link(let url) = item.target else { return #expect(Bool(false), "应当是链接") }
        #expect(url.absoluteString == "https://example.com/help")
        #expect(item.icon == .link)
    }

    @Test("打不开的菜单不显示")
    func unknown() {
        #expect(MenuItem(Menu(code: "x", resource: nil, title: "没有网址", icon: nil, link: nil)) == nil)
        #expect(MenuItem(menu(.deviceControl)) == nil)
    }

    @Test("契约里登记的每个菜单都有页面")
    func registered() throws {
        struct Contract: Decodable {
            struct Resource: Decodable { let code: String, place: String? }
            let resources: [Resource]
        }
        let file = try #require(Bundle(for: Marker.self).url(forResource: "app-resources", withExtension: "json"))
        let places = try JSONDecoder().decode(Contract.self, from: Data(contentsOf: file)).resources.filter { $0.place != nil }.map(\.code)
        #expect(Set(places) == Set(MenuPages.all.keys.map(\.code)))
    }

    @Test("页面标题和菜单名称一致")
    func title() {
        let menus = Menus(tabs: [menu(.device, title: "我的设备")], entries: [menu(.space)])
        #expect(MenuPages.title(of: .device, in: menus) == "我的设备")
        #expect(MenuPages.title(of: .space, in: menus) == "空间")
        #expect(MenuPages.title(of: .alarm, in: menus) == "告警")
        #expect(MenuPages.title(of: .home, in: nil) == "首页")
    }

    private func menu(_ resource: AppResource, title: String? = nil, icon: String? = nil) -> Menu {
        Menu(code: resource.code, resource: resource, title: title, icon: icon, link: nil)
    }
}

private final class Marker {}
