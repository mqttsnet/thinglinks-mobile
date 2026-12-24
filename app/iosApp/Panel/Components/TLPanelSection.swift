import DesignSystem
import SwiftUI

/// 给下面的组件分组，也可以写注意事项。没有卡片底色
struct TLPanelSection: View {
    let context: PanelContext

    var body: some View {
        VStack(alignment: .leading, spacing: TLSize.space1) {
            if let title = context.item.title { Text(title).font(.headline).accessibilityAddTraits(.isHeader) }
            if let note = context.item.options["note"] { Text(note).font(.footnote).foregroundStyle(Color.textSecondary) }
        }
        .foregroundStyle(Color.textPrimary)
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, TLSize.space1)
        .padding(.top, TLSize.space2)
    }
}
