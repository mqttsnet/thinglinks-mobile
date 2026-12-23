import DesignSystem
import SwiftUI

/// 卡片类页面的统一骨架：标题、页面背景、页边距和底部的主要操作。导航栈由 App 目录装配
struct ScreenScaffold<Content: View, Bottom: View>: View {
    let title: Text
    let content: Content
    let bottom: Bottom

    /// - Parameter bottom: 固定在底部的主要操作，内容再长也看得到
    init(title: Text, @ViewBuilder content: () -> Content, @ViewBuilder bottom: () -> Bottom = { EmptyView() }) {
        self.title = title
        self.content = content()
        self.bottom = bottom()
    }

    init(title: LocalizedStringKey, @ViewBuilder content: () -> Content, @ViewBuilder bottom: () -> Bottom = { EmptyView() }) {
        self.init(title: Text(title), content: content, bottom: bottom)
    }

    var body: some View {
        ScrollView {
            VStack(spacing: TLSize.space3) { content }
                .padding(.horizontal, TLSize.space4)
                .padding(.vertical, TLSize.space3)
        }
        .scrollDismissesKeyboard(.interactively)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            if Bottom.self != EmptyView.self {
                bottom
                    .padding(.horizontal, TLSize.space4)
                    .padding(.vertical, TLSize.space3)
                    .background(Color.surfacePage)
            }
        }
        .background(Color.surfacePage)
        .navigationTitle(title)
        .navigationBarTitleDisplayMode(.inline)
    }
}

#Preview {
    NavigationStack {
        ScreenScaffold(title: "tab.device") {
            TLCard { TLListRow("客厅", detail: "3 台设备") }
        } bottom: {
            TLButton("创建空间", fullWidth: true) {}
        }
    }
}
