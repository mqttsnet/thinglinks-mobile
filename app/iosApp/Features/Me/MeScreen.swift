import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct MeScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.access) private var access
    @Environment(\.openURL) private var openURL
    @State private var model = MeModel()
    @State private var accessFailure: String?

    var body: some View {
        ScreenScaffold(title: "tab.me") {
            ProfileCard(profile: model.profile, retry: { Task { await load() } }) { navigator.path.append(.tenants) }
            // 企业没有给他开通功能时只有这一个标签，要在这里说明
            if access?.isEmpty == true { noAccess }
            if access.has(.space) { totals }
            if !entries.isEmpty {
                TLCard {
                    ForEach(entries) { menu in
                        TLListRow(menu.title, press: { open(menu) }) { IconBadge(menu.icon) }
                            .accessibilityAddTraits(menu.isLink ? .isLink : [])
                    }
                }
            }
            TLCard {
                ChoiceRow(String(localized: "me.language"), options: languages, selection: Binding { app.language.chosen } set: { app.language.choose($0) }) {
                    IconBadge(.globe)
                }
                TLListRow(String(localized: "about.title"), press: { navigator.path.append(.about) }) { IconBadge(.info) }
            }
            SignOutButton { await app.signOut() }
            EnvironmentBadge(environment: app.config.environment, version: app.config.version)
        }
        .dialog(message: $accessFailure)
        .reloads(load)
    }

    private var noAccess: some View {
        TLCard(tone: .warn) {
            HStack(alignment: .top, spacing: TLSize.space3) {
                TLIcon.lock.image.resizable().frame(width: 22, height: 22).foregroundStyle(Color.warnText).accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text("access.empty.title").font(.headline)
                    Text("access.empty.message").font(.subheadline).foregroundStyle(.labelSecondary)
                    Button { Task { accessFailure = await app.loadAccess() } } label: {
                        Text("common.refresh")
                            .font(.subheadline.weight(.medium))
                            .foregroundStyle(.labelBrand)
                            .frame(minWidth: 44, minHeight: 44, alignment: .leading)
                            .contentShape(.rect)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.horizontal, TLSize.space4)
            .padding(.top, TLSize.space4)
            .padding(.bottom, TLSize.space1)
        }
    }

    private var totals: some View {
        TLCard {
            LoadStateView(model.totals, style: .section, retry: { Task { await model.loadTotals(app.client) } }) { totals in
                HStack {
                    count(totals.spaces, "me.spaces")
                    count(totals.devices, "me.devices")
                }
                .padding(.vertical, TLSize.space4)
            }
        }
    }

    private func count(_ value: Int, _ title: LocalizedStringKey) -> some View {
        VStack(spacing: 2) {
            Text("\(value)").font(.title2.bold().monospacedDigit())
            Text(title).font(.footnote).foregroundStyle(.labelSecondary)
        }
        .frame(maxWidth: .infinity)
        .accessibilityElement(children: .combine)
    }

    private var entries: [MenuItem] { app.menus?.entries.compactMap(MenuItem.init) ?? [] }

    private var languages: [Choice<AppLanguage?>] {
        [.init(value: nil, text: String(localized: "me.language.system"))] + AppLanguage.allCases.map { .init(value: $0, text: $0.name) }
    }

    private func open(_ menu: MenuItem) {
        switch menu.target {
        case let .page(route): navigator.path.append(route)
        case let .link(url): openURL(url)
        }
    }

    private func load() async {
        await model.load(app.client, tenantId: app.session?.tenantId, withSpaces: access.has(.space))
    }
}
