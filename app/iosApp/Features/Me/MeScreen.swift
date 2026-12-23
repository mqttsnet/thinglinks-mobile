import DesignSystem
import SwiftUI

struct MeScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = MeModel()

    var body: some View {
        ListScaffold {
            LoadStateView(model.profile, retry: load) { profile in
                Section {
                    HStack(spacing: TLSize.space3) {
                        TLIcon.user.image.foregroundStyle(Color.brand).accessibilityHidden(true)
                        VStack(alignment: .leading, spacing: 2) {
                            if let name = profile.user.nickName { Text(name).font(.headline) }
                            if let mobile = profile.mobile { Text(mobile).font(.subheadline).foregroundStyle(Color.textSecondary) }
                        }
                    }
                    .accessibilityElement(children: .combine)
                }
            }
            // 资料加载失败时也要能切换企业和退出登录
            Section {
                NavigationLink(value: Route.tenants) {
                    // 没有值时 LabeledContent 会丢掉无障碍名称
                    if let tenantName { LabeledContent("me.tenant", value: tenantName) } else { Text("me.tenant") }
                }
            }
            Section { SignOutButton { await app.signOut() } }
        }
        .navigationTitle("tab.me")
        .task { await model.load(app.client, tenantId: app.session?.tenantId) }
        .refreshable { await model.load(app.client, tenantId: app.session?.tenantId) }
    }

    private var tenantName: String? {
        if case let .loaded(profile) = model.profile { profile.tenant?.name } else { nil }
    }

    private func load() {
        Task { await model.load(app.client, tenantId: app.session?.tenantId) }
    }
}
