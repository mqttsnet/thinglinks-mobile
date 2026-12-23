import SwiftUI

/// 一般字号横排，辅助功能的大字号改成竖排，避免挤在一起
struct AdaptiveStack<Content: View>: View {
    var spacing: CGFloat?
    @ViewBuilder let content: Content
    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        let layout = typeSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: spacing))
            : AnyLayout(HStackLayout(spacing: spacing))
        layout { content }
    }
}

#Preview {
    AdaptiveStack {
        Text("所属网关")
        Text("泵房网关")
    }
}
