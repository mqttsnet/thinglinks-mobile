import SwiftUI

@main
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
