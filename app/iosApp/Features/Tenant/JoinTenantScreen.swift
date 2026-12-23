import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct JoinTenantScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = JoinTenantModel()
    @State private var keyword = ""
    @State private var chosen: JoinableTenant?
    @State private var attempt = 0

    var body: some View {
        ListScaffold {
            LoadStateView(model.tenants, retry: { attempt += 1 }) { tenants in
                if tenants.isEmpty {
                    TLStateView(.empty, title: String(localized: "tenant.join.empty")).plainListRow()
                } else {
                    Section { ForEach(tenants, id: \.id, content: row) }
                }
            }
        }
        .navigationTitle("tenant.join.title")
        .navigationBarTitleDisplayMode(.inline)
        .searchable(text: $keyword, placement: .navigationBarDrawer(displayMode: .always), prompt: "tenant.join.search")
        .task(id: "\(attempt)-\(keyword)") {
            // 等输入停下来再搜索
            if !keyword.isEmpty { try? await Task.sleep(for: .milliseconds(300)) }
            if !Task.isCancelled { await model.load(app.client, keyword: keyword) }
        }
        .alert(
            chosen.map { String(localized: "tenant.join.confirm \($0.name)") } ?? "",
            isPresented: Binding { chosen != nil } set: { if !$0 { chosen = nil } },
            presenting: chosen
        ) { tenant in
            Button("common.cancel", role: .cancel) {}
            Button("tenant.join.action") { Task { await model.join(app.client, id: tenant.id) } }
        }
        .messageAlert(Bindable(model.submit).message)
    }

    private func row(_ tenant: JoinableTenant) -> some View {
        Button { chosen = tenant } label: {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(tenant.name).foregroundStyle(Color.textPrimary)
                    if let describe = tenant.describe, !describe.isEmpty {
                        Text(describe).font(.footnote).foregroundStyle(Color.textSecondary)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                if model.joining == tenant.id { ProgressView() }
            }
        }
        .disabled(model.submit.running)
    }
}
