import Observation
import SwiftUI

/// 一个导航栈的跳转状态，页面用 `@Environment(Navigator.self)` 取得
@MainActor
@Observable
final class Navigator {
    var path: [Route] = []
    var sheet: Route?
    /// 操作成功后的短提示。放在这里，返回上一页后还能看到
    var toast: String?

    /// 打开扫码、链接或通知的目标，弹出页面会挡住它，先关掉
    func open(_ route: Route) {
        sheet = nil
        if path.last != route { path.append(route) }
    }

    /// 空间已经不在了，关掉这个空间的全部页面
    func leaveSpace() {
        sheet = nil
        if let first = path.firstIndex(where: \.isInSpace) { path.removeSubrange(first...) }
    }

    /// 加入空间后，用新页面换掉扫码、输入和预览这几页
    func finishJoining(with route: Route?) {
        path = path.filter { !$0.isJoining } + [route].compactMap { $0 }
    }
}

/// 给一级页面提供导航栈和弹出页面
struct NavigationHost<Root: View>: View {
    private let root: Root
    @State private var navigator: Navigator

    /// - Parameter navigator: 外面要打开页面时由外面创建
    init(navigator: Navigator = Navigator(), @ViewBuilder root: () -> Root) {
        self.root = root()
        _navigator = State(initialValue: navigator)
    }

    var body: some View {
        NavigationStack(path: $navigator.path) {
            root.navigationDestination(for: Route.self) { $0.screen }
        }
        .toast($navigator.toast)
        .sheet(item: $navigator.sheet) { route in SheetScaffold { route.screen }.appPrompts(inSheet: true) }
        .environment(navigator)
    }
}

private struct Reloading: ViewModifier {
    let load: () async -> Void
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var visible = false

    func body(content: Content) -> some View {
        content
            // 从下一页返回时也会重新执行
            .task { await load() }
            .refreshable { await load() }
            .onAppear { visible = true }
            .onDisappear { visible = false }
            .onChange(of: navigator.sheet) { _, sheet in
                if sheet == nil, visible { Task { await load() } }
            }
            .onChange(of: app.network.recoveries) { if visible { Task { await load() } } }
    }
}

extension View {
    /// 页面出现、弹出页面关闭、断网恢复和下拉时重新取数据，其他页面改过的内容不会留在界面上
    func reloads(_ load: @escaping () async -> Void) -> some View { modifier(Reloading(load: load)) }
}
