import DesignSystem
import SwiftUI

/// 卡片分组的标题，右侧可以放一个操作
struct SectionHeader<Action: View>: View {
    let title: LocalizedStringKey
    let action: Action

    init(_ title: LocalizedStringKey, @ViewBuilder action: () -> Action = { EmptyView() }) {
        self.title = title
        self.action = action()
    }

    var body: some View {
        HStack {
            Text(title)
                .font(.headline)
                .foregroundStyle(Color.textPrimary)
                .accessibilityAddTraits(.isHeader)
                .frame(maxWidth: .infinity, alignment: .leading)
            action.font(.subheadline)
        }
        .frame(minHeight: 44, alignment: .bottom)
        .padding(.horizontal, TLSize.space1)
    }
}

#Preview {
    SectionHeader("home.favorites.title") { Button("common.edit") {} }.padding()
}
