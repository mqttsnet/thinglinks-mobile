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
        ScreenScaffold(title: "tenant.join.title") {
            LoadStateView(model.tenants, retry: { attempt += 1 }) { tenants in
                if tenants.isEmpty { TLStateView(.empty, title: String(localized: "tenant.join.empty")) }
                ForEach(tenants, id: \.id, content: card)
            }
        }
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

    private func card(_ tenant: JoinableTenant) -> some View {
        Button { chosen = tenant } label: {
            TLCard {
                AdaptiveStack(spacing: TLSize.space3) {
                    InitialBadge(name: tenant.name)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(tenant.name).font(.headline)
                        if let describe = tenant.describe, !describe.isEmpty {
                            Text(describe).font(.footnote).foregroundStyle(.labelSecondary)
                        }
                    }
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    if model.joining == tenant.id { ProgressView() }
                }
                .padding(TLSize.space4)
            }
        }
        .buttonStyle(.plain)
        .disabled(model.submit.running)
    }
}
