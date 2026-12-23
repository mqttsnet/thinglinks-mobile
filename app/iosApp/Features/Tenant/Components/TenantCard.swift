import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// “我的企业”里的一家。当前企业是重点卡，停用的不能点
struct TenantCard: View {
    let tenant: Tenant
    let current: Bool
    /// 正在切换或设为默认
    let busy: Bool
    let enter: () -> Void
    let setDefault: () -> Void

    var body: some View {
        TLCard(tone: current ? .hero : .plain) {
            // 禁用的按钮会整块变淡，当前企业反而看不清，所以不能点的不做成按钮
            if current || !tenant.available {
                header.accessibilityElement(children: .combine)
            } else {
                Button(action: enter) { header.contentShape(.rect) }.buttonStyle(.plain)
            }
            if tenant.available, !isDefault {
                TLButton(String(localized: "tenant.list.setDefault"), variant: .secondary, fullWidth: true, press: setDefault)
                    .padding([.horizontal, .bottom], TLSize.space4)
            }
        }
    }

    private var header: some View {
        AdaptiveStack(spacing: TLSize.space3) {
            InitialBadge(name: tenant.name, onHero: current).opacity(tenant.available ? 1 : 0.5)
            Text(tenant.name)
                .font(.headline)
                .foregroundStyle(tenant.available ? .labelPrimary : .labelTertiary)
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
            HStack(spacing: TLSize.space1) {
                if current { TLTag(String(localized: "tenant.list.current")) }
                if isDefault { TLTag(String(localized: "tenant.list.default"), tone: .brand) }
                if !tenant.available { TLTag(String(localized: "tenant.list.disabled")) }
                if busy { ProgressView() }
            }
        }
        .padding(TLSize.space4)
    }

    private var isDefault: Bool { tenant.isDefault?.boolValue == true }
}
