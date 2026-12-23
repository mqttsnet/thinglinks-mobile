import DesignSystem
import SwiftUI

/// 卡片类页面的统一骨架：标题、页面背景和页边距。导航栈由 App 目录装配
struct ScreenScaffold<Content: View>: View {
    let title: LocalizedStringKey
    @ViewBuilder let content: Content

    var body: some View {
        ScrollView {
            VStack(spacing: TLSize.space3) { content }
                .padding(.horizontal, TLSize.space4)
                .padding(.vertical, TLSize.space3)
        }
        .scrollDismissesKeyboard(.interactively)
        .background(Color.surfacePage)
        .navigationTitle(title)
    }
}

#Preview {
    NavigationStack {
        ScreenScaffold(title: "tab.device") {
            TLCard { TLListRow("客厅", detail: "3 台设备") }
        }
    }
}
