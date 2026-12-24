import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct MeScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model = MeModel()
    @State private var accessFailure: String?

    var body: some View {
        ScreenScaffold(title: "tab.me") {
            ProfileCard(profile: model.profile, retry: { Task { await load() } }) { navigator.path.append(.tenants) }
            // 企业没有给他开通功能时只有这一个标签，要在这里说明
            if app.access?.isEmpty == true { noAccess }
            if hasSpaces {
                totals
                TLCard {
                    TLListRow(String(localized: "me.spaces"), press: { navigator.path.append(.spaces) }) { IconBadge(.layers) }
                }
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

    private var hasSpaces: Bool { app.access?.has(resource: .space) == true }

    private func load() async {
        await model.load(app.client, tenantId: app.session?.tenantId, withSpaces: hasSpaces)
    }
}
