import DesignSystem
import SwiftUI

/// 弹出的表单页，底部是“保存”。内容改过还没保存时，关闭、切换企业或打开其他页面前都会先问
struct FormSheet<Content: View>: View {
    let title: String.LocalizationValue
    let changed: Bool
    let running: Bool
    /// 内容自己能滚动时传 false，例如系统列表
    var scrolls = true
    /// 内容还没有加载好时不能保存
    var ready = true
    let save: () -> Void
    @ViewBuilder let content: Content
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        TLSheet(String(localized: title), unsaved: changed || running, scrolls: scrolls, close: { dismiss() }) {
            content
        } footer: {
            TLButton(String(localized: "common.save"), loading: running, fullWidth: true, press: save).disabled(!ready)
        }
        .unsaved(changed)
    }
}

#Preview {
    FormSheet(title: "room.create", changed: false, running: false) {} content: { TLTextField("房间名称", text: .constant("")) }
        .environment(AppModel())
}
