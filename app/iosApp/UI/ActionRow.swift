import DesignSystem
import SwiftUI

/// 操作行的外观：图标和文字。点击由外面的按钮处理
struct ActionRow: View {
    let icon: TLIcon
    let title: LocalizedStringKey
    var destructive = false
    var loading = false
    /// 空间身份不够，点了只说明原因
    var locked = false

    var body: some View {
        HStack(spacing: TLSize.space3) {
            icon.image.resizable().frame(width: 22, height: 22).accessibilityHidden(true)
                .foregroundStyle(destructive ? Color.dangerText : .brand)
            Text(title)
                .foregroundStyle(destructive ? Color.dangerText : .textPrimary)
                .frame(maxWidth: .infinity, alignment: .leading)
            if loading { ProgressView() }
            if locked { TLIcon.lock.image.resizable().frame(width: 16, height: 16).foregroundStyle(.labelTertiary).accessibilityHidden(true) }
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
        ActionRow(icon: .edit, title: "space.device.edit", locked: true)
    }
}
