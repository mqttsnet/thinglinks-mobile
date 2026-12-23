import DesignSystem
import SwiftUI

/// 列表类页面的统一骨架：系统分组列表加上统一的背景色
struct ListScaffold<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        List {
            Group { content }.listRowBackground(Color.surfaceCard)
        }
        .scrollContentBackground(.hidden)
        .background(Color.surfacePage)
    }
}

#Preview {
    NavigationStack {
        ListScaffold {
            Section { Text("青禾示范园") }
            Section { Button("退出登录", role: .destructive) {} }
        }
        .navigationTitle("tab.me")
    }
}
