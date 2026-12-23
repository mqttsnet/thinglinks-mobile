import DesignSystem
import SwiftUI

/// 登录类页面的版式：上面是标志和插图，下面一张表单卡片
struct AccountScaffold<Content: View, Footer: View>: View {
    let illustration: TLIllustration
    let title: LocalizedStringKey
    let message: Text
    @ViewBuilder let content: Content
    @ViewBuilder let footer: Footer

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                illustration.image
                    .resizable()
                    .scaledToFit()
                    .frame(maxWidth: 330)
                    .frame(maxWidth: .infinity, alignment: .trailing)
                    .padding(.top, TLSize.space4)
                    .overlay(alignment: .topLeading) { TLLogo().padding(.leading, TLSize.space1).padding(.top, TLSize.space5) }
                card
                    // 插图底部的台面压在卡片后面
                    .padding(.top, -10)
                footer.padding(.top, TLSize.space5)
            }
            .padding(.horizontal, TLSize.space4)
            .padding(.bottom, TLSize.space6)
        }
        .scrollBounceBehavior(.basedOnSize)
        .scrollDismissesKeyboard(.interactively)
        .background(alignment: .top) {
            LinearGradient(colors: [.brandSoft, .surfacePage], startPoint: .top, endPoint: .bottom).frame(height: 330).ignoresSafeArea()
        }
        .background(Color.surfacePage)
    }

    private var card: some View {
        VStack(alignment: .leading, spacing: TLSize.space5) {
            VStack(alignment: .leading, spacing: TLSize.space1) {
                Text(title).font(.title3.bold()).foregroundStyle(Color.textPrimary).accessibilityAddTraits(.isHeader)
                message.font(.subheadline).foregroundStyle(Color.textSecondary)
            }
            content
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(TLSize.space5)
        .background {
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .fill(Color.surfaceCard)
                .shadow(color: .black.opacity(0.06), radius: 12, y: 4)
        }
    }
}

extension AccountScaffold where Footer == EmptyView {
    init(illustration: TLIllustration, title: LocalizedStringKey, message: Text, @ViewBuilder content: () -> Content) {
        self.init(illustration: illustration, title: title, message: message, content: content) { EmptyView() }
    }
}

#Preview {
    AccountScaffold(illustration: .signIn, title: "auth.signIn.title", message: Text("auth.signIn.subtitle")) {
        TLButton("获取验证码", fullWidth: true) {}
    }
}
