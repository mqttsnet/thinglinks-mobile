import SwiftUI

/// 程序入口。清数据要早于界面框架启动，否则框架可能已经按清掉以前的语言取过文案
@main
@MainActor
enum Launcher {
    static func main() {
        #if DEBUG
        LaunchOptions.resetIfNeeded()
        #endif
        ThingLinksApp.main()
    }
}

struct ThingLinksApp: App {
    @UIApplicationDelegateAdaptor private var delegate: AppDelegate

    var body: some Scene {
        WindowGroup {
            #if DEBUG
            if !LaunchOptions.isUnitTesting { root }
            #else
            root
            #endif
        }
    }

    private var root: some View {
        RootView().environment(delegate.model).onOpenURL { delegate.model.open($0) }
    }
}
