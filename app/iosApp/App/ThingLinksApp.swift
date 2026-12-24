import SwiftUI

@main
struct ThingLinksApp: App {
    @UIApplicationDelegateAdaptor private var delegate: AppDelegate

    var body: some Scene {
        WindowGroup {
            RootView().environment(delegate.model).onOpenURL { delegate.model.open($0) }
        }
    }
}
