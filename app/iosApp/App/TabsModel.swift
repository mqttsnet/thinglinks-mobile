import Observation

/// 标签栏的状态：正在看哪个标签，每个标签打开了哪些页面。标签由平台配置，随时会增减
@MainActor
@Observable
final class TabsModel {
    private var selection: String?
    /// 用到时才创建，创建时不能触发界面更新
    @ObservationIgnored private var navigators: [String: Navigator] = [:]

    /// 正在看的标签。它被收回时是第一个
    func current(in tabs: [String]) -> String {
        selection.flatMap { tabs.contains($0) ? $0 : nil } ?? tabs[0]
    }

    func select(_ tab: String) {
        selection = tab
    }

    func navigator(for tab: String) -> Navigator {
        if let navigator = navigators[tab] { return navigator }
        let navigator = Navigator()
        navigators[tab] = navigator
        return navigator
    }

    /// 标签增减后调用。记住现在看的标签，以后收回的又放开时不会突然跳回去；收回的标签里打开的页面也不再保留
    func settle(_ tabs: [String]) {
        let current = current(in: tabs)
        if selection != current { selection = current }
        navigators = navigators.filter { tabs.contains($0.key) }
    }

    /// 在正在看的标签里打开页面。可能在用户回答问题之后才执行，所以到这时才看是哪个标签
    func open(_ route: Route) {
        if let selection { navigator(for: selection).open(route) }
    }
}
