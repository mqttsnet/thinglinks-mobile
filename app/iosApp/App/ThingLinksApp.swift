import SwiftUI

@main
struct ThingLinksApp: App {
    @State private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(model)
                .task { await model.observeSession() }
                .task { await model.observeAccess() }
                .task { await model.keepAccessUpdated() }
        }
    }
}
