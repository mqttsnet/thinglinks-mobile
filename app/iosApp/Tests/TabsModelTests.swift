import Testing

@testable import ThingLinks

@Suite("标签栏")
@MainActor
struct TabsModelTests {
    private let tabs = TabsModel()

    @Test("开始时看第一个，以后顺序变了也不跳走")
    func keepsSelection() {
        #expect(tabs.current(in: ["home", "device", "me"]) == "home")
        tabs.settle(["home", "device", "me"])
        #expect(tabs.current(in: ["device", "home", "me"]) == "home")
    }

    @Test("正在看的标签被收回时回到第一个，再放开也不跳回去")
    func revoked() {
        tabs.settle(["home", "alarm", "me"])
        tabs.select("alarm")
        tabs.settle(["home", "me"])
        #expect(tabs.current(in: ["home", "me"]) == "home")
        #expect(tabs.current(in: ["home", "alarm", "me"]) == "home")
    }

    @Test("收回的标签里打开的页面不保留，其他标签的保留")
    func dropsPages() {
        tabs.settle(["home", "alarm", "me"])
        tabs.navigator(for: "alarm").path = [.spaces]
        tabs.navigator(for: "me").path = [.about]
        tabs.settle(["home", "me"])
        tabs.settle(["home", "alarm", "me"])
        #expect(tabs.navigator(for: "alarm").path.isEmpty)
        #expect(tabs.navigator(for: "me").path == [.about])
    }

    @Test("打开目标时用正在看的标签，先关掉弹出页面")
    func open() {
        tabs.settle(["home", "me"])
        tabs.select("me")
        tabs.navigator(for: "me").sheet = .createSpace
        tabs.open(.invitation(token: "t"))
        #expect(tabs.navigator(for: "me").path == [.invitation(token: "t")])
        #expect(tabs.navigator(for: "me").sheet == nil)
        #expect(tabs.navigator(for: "home").path.isEmpty)
    }

    @Test("离开空间时关掉这个空间的全部页面")
    func leaveSpace() {
        let navigator = tabs.navigator(for: "home")
        navigator.path = [.spaces, .space(id: "1"), .members(space: "1")]
        navigator.leaveSpace()
        #expect(navigator.path == [.spaces])
    }

    @Test("加入空间后换掉扫码、输入和预览这几页")
    func finishJoining() {
        let navigator = tabs.navigator(for: "home")
        navigator.path = [.spaces, .scan, .joinSpace, .invitation(token: "t")]
        navigator.finishJoining(with: .space(id: "1"))
        #expect(navigator.path == [.spaces, .space(id: "1")])
    }
}
