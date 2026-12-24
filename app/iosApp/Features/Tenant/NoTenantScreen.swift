import DesignSystem
import SwiftUI

struct NoTenantScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model = NoTenantModel()

    var body: some View {
        GuideScaffold(illustration: .tenant, title: "tenant.none.title", message: "tenant.none.message", options: [
            GuideOption(icon: .building, title: "tenant.join.title", detail: "tenant.none.join.detail") { navigator.path.append(.joinTenant) },
            GuideOption(icon: .scan, title: "tenant.none.scan", detail: "tenant.none.scan.detail") { navigator.path.append(.scan) },
            GuideOption(icon: .refresh, title: "common.refresh", detail: "tenant.none.refresh.detail", loading: model.submit.running) {
                Task { await model.refresh(app.client) }
            },
        ]) {
            SignOutButton { await app.signOut() }
        }
        .disabled(model.submit.running)
        .dialog(message: Bindable(model.submit).message)
    }
}

#Preview {
    NavigationHost { NoTenantScreen() }.environment(AppModel())
}
