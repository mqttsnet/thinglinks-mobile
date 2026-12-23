import Observation
import SwiftUI

/// 一个导航栈的跳转状态，页面用 `@Environment(Navigator.self)` 取得
@MainActor
@Observable
final class Navigator {
    var path: [Route] = []
    var sheet: Route?
}

/// 给一级页面提供导航栈和弹出页面
struct NavigationHost<Root: View>: View {
    @ViewBuilder let root: Root
    @State private var navigator = Navigator()

    var body: some View {
        NavigationStack(path: $navigator.path) {
            root.navigationDestination(for: Route.self) { $0.screen }
        }
        .sheet(item: $navigator.sheet) { route in SheetScaffold { route.screen } }
        .environment(navigator)
    }
}
