import DesignSystem
import SwiftUI

/// 一级页面的统一骨架：大标题、页面背景和页边距
struct ScreenScaffold<Content: View>: View {
    let title: LocalizedStringKey
    @ViewBuilder let content: Content

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: TLSize.space3) { content }
                    .padding(.horizontal, TLSize.space4)
                    .padding(.vertical, TLSize.space3)
            }
            .background(Color.surfacePage)
            .navigationTitle(title)
        }
    }
}

#Preview {
    ScreenScaffold(title: "tab.device") {
        TLCard { TLListRow("客厅", detail: "3 台设备") }
    }
}
