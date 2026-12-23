import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// “我的”的重点卡：上面是我，下面是当前企业。资料加载失败时也要能切换企业
struct ProfileCard: View {
    let profile: LoadState<MeModel.Profile>
    let retry: () -> Void
    let switchTenant: () -> Void

    var body: some View {
        TLCard(tone: .hero) {
            VStack(spacing: TLSize.space4) {
                LoadStateView(profile, style: .section, retry: retry) { profile in
                    AdaptiveStack(spacing: TLSize.space3) {
                        TLAvatar(profile.user.nickName ?? "", size: .l)
                        VStack(alignment: .leading, spacing: 2) {
                            if let name = profile.user.nickName { Text(name).font(.title3.bold()) }
                            if let mobile = profile.mobile { Text(mobile).font(.subheadline) }
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .accessibilityElement(children: .combine)
                }
                .tint(Color.brandOn)
                tenant
            }
            .padding(TLSize.space4)
        }
    }

    private var tenant: some View {
        Button(action: switchTenant) {
            AdaptiveStack(spacing: TLSize.space3) {
                if let tenantName { InitialBadge(name: tenantName, onHero: true) }
                VStack(alignment: .leading, spacing: 2) {
                    Text("me.tenant").font(.caption)
                    if let tenantName { Text(tenantName).font(.subheadline.weight(.semibold)).multilineTextAlignment(.leading) }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                TLTag(String(localized: "tenant.switch"))
            }
            .padding(TLSize.space3)
            .frame(minHeight: 52)
            .background(.black.opacity(0.14), in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
    }

    private var tenantName: String? {
        if case let .loaded(profile) = profile { profile.tenant?.name } else { nil }
    }
}
