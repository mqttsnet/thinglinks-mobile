import DesignSystem
import SwiftUI

/// 操作行的外观：图标和文字。点击由外面的按钮处理
struct ActionRow: View {
    let icon: TLIcon
    let title: LocalizedStringKey
    var destructive = false
    var loading = false

    var body: some View {
        HStack(spacing: TLSize.space3) {
            icon.image.resizable().frame(width: 22, height: 22).accessibilityHidden(true)
                .foregroundStyle(destructive ? Color.dangerText : .brand)
            Text(title)
                .foregroundStyle(destructive ? Color.dangerText : .textPrimary)
                .frame(maxWidth: .infinity, alignment: .leading)
            if loading { ProgressView() }
        }
        .padding(.horizontal, TLSize.space4)
        .padding(.vertical, TLSize.space3)
        .frame(minHeight: 52)
        .contentShape(.rect)
    }
}

#Preview {
    TLCard {
        ActionRow(icon: .edit, title: "space.device.edit")
        ActionRow(icon: .trash, title: "space.device.unbind", destructive: true)
    }
}
