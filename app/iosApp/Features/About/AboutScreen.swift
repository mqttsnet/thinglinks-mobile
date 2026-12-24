import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 关于：版本、协议和开源许可
struct AboutScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.openURL) private var openURL

    var body: some View {
        ScreenScaffold(title: "about.title") {
            VStack(spacing: TLSize.space2) {
                TLLogo().accessibilityHidden(true)
                Text(verbatim: "ThingLinks").font(.title3.bold()).accessibilityAddTraits(.isHeader)
                Text(app.config.environment.label(version: app.config.version)).font(.subheadline).foregroundStyle(Color.textSecondary)
            }
            .padding(.vertical, TLSize.space5)
            TLCard {
                link("privacy.terms", to: app.config.terms)
                link("privacy.policy", to: app.config.policy)
                TLListRow(String(localized: "about.licenses"), press: { navigator.path.append(.licenses) })
            }
        }
    }

    /// 没有配置地址时不显示
    @ViewBuilder
    private func link(_ title: String.LocalizationValue, to url: URL?) -> some View {
        if let url {
            TLListRow(String(localized: title), press: { openURL(url) }).accessibilityAddTraits(.isLink)
        }
    }
}

#Preview {
    NavigationHost { AboutScreen() }.environment(AppModel())
}
