import DesignSystem
import SwiftUI

/// 开源许可：用到的全部组件
struct LicenseListScreen: View {
    @Environment(Navigator.self) private var navigator

    var body: some View {
        ScreenScaffold(title: "about.licenses") {
            TLCard {
                ForEach(LicenseBook.bundled.components) { license in
                    TLListRow(license.name, detail: "\(license.version), \(license.license)", press: { navigator.path.append(.license(license)) })
                }
            }
        }
    }
}

/// 一个组件的版权声明和协议全文。协议是英文原文，不翻译
struct LicenseScreen: View {
    let license: License
    @Environment(\.openURL) private var openURL

    var body: some View {
        ScreenScaffold(title: Text(verbatim: license.name)) {
            TLCard {
                VStack(alignment: .leading, spacing: TLSize.space1) {
                    Text(verbatim: license.name).font(.headline).accessibilityAddTraits(.isHeader)
                    Text(verbatim: "\(license.version), \(license.license)").font(.subheadline).foregroundStyle(.labelSecondary)
                    if let copyright = license.copyright { Text(verbatim: copyright).font(.subheadline) }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(TLSize.space4)
                TLListRow(String(localized: "about.license.website"), press: { openURL(license.url) }) { IconBadge(.link) }
                    .accessibilityAddTraits(.isLink)
            }
            LazyVStack(alignment: .leading, spacing: TLSize.space3) {
                ForEach(Array(LicenseBook.bundled.paragraphs(of: license).enumerated()), id: \.offset) { _, paragraph in
                    Text(verbatim: paragraph)
                }
            }
            .font(.footnote)
            .foregroundStyle(Color.textSecondary)
            .padding(.horizontal, TLSize.space1)
            .environment(\.locale, Locale(identifier: "en"))
        }
    }
}

#Preview("列表") {
    NavigationHost { LicenseListScreen() }.environment(AppModel())
}

#Preview("详情") {
    if let license = LicenseBook.bundled.components.first {
        NavigationHost { LicenseScreen(license: license) }.environment(AppModel())
    }
}
