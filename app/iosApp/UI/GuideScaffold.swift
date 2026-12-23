import DesignSystem
import SwiftUI

/// 引导页里的一个选项
struct GuideOption: Identifiable {
    let icon: TLIcon
    let title: LocalizedStringKey
    let detail: LocalizedStringKey
    var loading = false
    let press: () -> Void

    var id: String { icon.rawValue }
}

/// 引导类页面的版式：插图和说明在上面，下面是可以做的几件事
struct GuideScaffold<Footer: View>: View {
    let illustration: TLIllustration
    let title: LocalizedStringKey
    let message: LocalizedStringKey
    let options: [GuideOption]
    @ViewBuilder var footer: Footer

    var body: some View {
        ScrollView {
            VStack(spacing: TLSize.space3) {
                TLCard(tone: .tint) {
                    VStack(spacing: TLSize.space2) {
                        illustration.image.resizable().scaledToFit().frame(maxWidth: 288)
                        Text(title).font(.title3.bold()).accessibilityAddTraits(.isHeader)
                        Text(message).font(.subheadline).foregroundStyle(.labelSecondary)
                    }
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, TLSize.space5)
                    .padding(.vertical, TLSize.space4)
                }
                ForEach(options, content: row)
                footer
            }
            .padding(.horizontal, TLSize.space4)
            .padding(.vertical, TLSize.space3)
        }
        .background(Color.surfacePage)
    }

    private func row(_ option: GuideOption) -> some View {
        Button(action: option.press) {
            TLCard {
                HStack(spacing: TLSize.space3) {
                    IconBadge(option.icon)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(option.title).font(.headline)
                        Text(option.detail).font(.footnote).foregroundStyle(.labelSecondary)
                    }
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    if option.loading {
                        ProgressView()
                    } else {
                        TLIcon.chevronRight.image.resizable().frame(width: 16, height: 16).foregroundStyle(.labelTertiary).accessibilityHidden(true)
                    }
                }
                .padding(TLSize.space4)
            }
        }
        .buttonStyle(.plain)
        .disabled(option.loading)
    }
}

extension GuideScaffold where Footer == EmptyView {
    init(illustration: TLIllustration, title: LocalizedStringKey, message: LocalizedStringKey, options: [GuideOption]) {
        self.init(illustration: illustration, title: title, message: message, options: options) { EmptyView() }
    }
}

#Preview {
    GuideScaffold(illustration: .tenant, title: "tenant.none.title", message: "tenant.none.message", options: [
        GuideOption(icon: .building, title: "tenant.join.title", detail: "tenant.none.join.detail") {},
        GuideOption(icon: .refresh, title: "common.refresh", detail: "tenant.none.refresh.detail", loading: true) {},
    ])
}
