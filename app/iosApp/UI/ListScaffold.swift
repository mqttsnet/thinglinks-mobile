import DesignSystem
import SwiftUI

/// 列表类页面的统一骨架：系统分组列表加上统一的背景色。要拖动排序时用它，其他页面用 ScreenScaffold
struct ListScaffold<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        List {
            Group { content }.listRowBackground(Color.surfaceCard)
        }
        .scrollContentBackground(.hidden)
        .background(Color.surfacePage)
        .navigationBarTitleDisplayMode(.inline)
    }
}

#Preview {
    NavigationStack {
        ListScaffold {
            Section { Text("青禾示范园") }
            Section { Text("泵房") }
        }
        .navigationTitle("tab.me")
    }
}
