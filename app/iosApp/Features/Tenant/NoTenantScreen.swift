import DesignSystem
import SwiftUI

struct NoTenantScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = NoTenantModel()

    var body: some View {
        ListScaffold {
            TLStateView(.empty, title: String(localized: "tenant.none.title"), message: String(localized: "tenant.none.message"))
                .plainListRow()
            Section {
                NavigationLink("tenant.join.title", value: Route.joinTenant)
                Button { Task { await model.refresh(app.client) } } label: {
                    HStack {
                        Text("common.refresh").frame(maxWidth: .infinity, alignment: .leading)
                        if model.submit.running { ProgressView() }
                    }
                }
                .disabled(model.submit.running)
            }
            Section {
                SignOutButton { await app.signOut() }
            }
        }
        .messageAlert(Bindable(model.submit).message)
    }
}

#Preview {
    NavigationHost { NoTenantScreen() }.environment(AppModel())
}
