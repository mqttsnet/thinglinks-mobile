import DesignSystem
import SwiftUI

/// 两列小卡片，辅助功能的大字号改成一列
struct TileGrid<Content: View>: View {
    @ViewBuilder let content: Content
    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        let column = GridItem(.flexible(), spacing: TLSize.space3, alignment: .top)
        LazyVGrid(columns: Array(repeating: column, count: typeSize.isAccessibilitySize ? 1 : 2), spacing: TLSize.space3) { content }
    }
}

#Preview {
    TileGrid { ForEach(1 ..< 4) { index in TLCard { TLListRow("房间 \(index)") } } }
        .padding()
        .background(Color.surfacePage)
}
