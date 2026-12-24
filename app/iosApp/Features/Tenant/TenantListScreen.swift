import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct TenantListScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model = TenantListModel()

    var body: some View {
        ScreenScaffold(title: "tenant.list.title") {
            LoadStateView(model.tenants, retry: { Task { await model.load(app.client) } }) { tenants in
                // 当前企业放最前面
                let current = app.session?.tenantId
                ForEach(tenants.filter { $0.id == current } + tenants.filter { $0.id != current }, id: \.id) { tenant in
                    TenantCard(tenant: tenant, current: tenant.id == current, busy: model.busy == tenant.id) {
                        Task { await model.enter(app.client, id: tenant.id) }
                    } setDefault: {
                        Task { await model.setDefault(app.client, id: tenant.id) }
                    }
                }
            }
        } bottom: {
            TLButton(String(localized: "tenant.list.joinOther"), fullWidth: true) { navigator.path.append(.joinTenant) }
        }
        .disabled(model.submit.running)
        .reloads { await model.load(app.client) }
        .dialog(message: Bindable(model.submit).message)
    }
}
