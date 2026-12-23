import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct TenantListScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = TenantListModel()

    var body: some View {
        ListScaffold {
            LoadStateView(model.tenants, retry: load) { tenants in
                Section { ForEach(tenants, id: \.id, content: row) }
            }
            Section { NavigationLink("tenant.list.joinOther", value: Route.joinTenant) }
        }
        .navigationTitle("tenant.list.title")
        .navigationBarTitleDisplayMode(.inline)
        .task { await model.load(app.client) }
        .refreshable { await model.load(app.client) }
        .messageAlert(Bindable(model.submit).message)
    }

    private func row(_ tenant: Tenant) -> some View {
        let current = tenant.id == app.session?.tenantId
        return HStack(spacing: TLSize.space3) {
            Button { Task { await model.enter(app.client, id: tenant.id) } } label: {
                VStack(alignment: .leading, spacing: 2) {
                    Text(tenant.name).foregroundStyle(tenant.available ? Color.textPrimary : .textTertiary)
                    if !tenant.available {
                        Text("tenant.list.disabled").font(.footnote).foregroundStyle(Color.textTertiary)
                    } else if current {
                        HStack(spacing: TLSize.space1) {
                            TLIcon.check.image.resizable().frame(width: 16, height: 16).accessibilityHidden(true)
                            Text("tenant.list.current").font(.footnote)
                        }
                        .foregroundStyle(Color.brand)
                    }
                }
                .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
                .contentShape(.rect)
            }
            .disabled(current || !tenant.available)
            if model.busy == tenant.id {
                ProgressView()
            } else if tenant.isDefault?.boolValue == true {
                Text("tenant.list.default").font(.footnote).foregroundStyle(Color.textSecondary)
            } else if tenant.available {
                Button { Task { await model.setDefault(app.client, id: tenant.id) } } label: {
                    Text("tenant.list.setDefault").font(.footnote).frame(minHeight: 44).contentShape(.rect)
                }
            }
        }
        // 一行里有两个按钮，要用 borderless 才能分别点击
        .buttonStyle(.borderless)
        .disabled(model.submit.running)
    }

    private func load() {
        Task { await model.load(app.client) }
    }
}
