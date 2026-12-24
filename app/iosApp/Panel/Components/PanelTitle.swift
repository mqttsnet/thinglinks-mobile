import DesignSystem
import SwiftUI

/// 组件的图标和名称，字号和颜色由外面决定。不认识的图标不显示
struct PanelTitle: View {
    let context: PanelContext
    @ScaledMetric private var iconSize: CGFloat = 18

    var body: some View {
        HStack(spacing: TLSize.space2) {
            if let icon = context.item.icon.flatMap(TLIcon.init(rawValue:)) {
                icon.image.resizable().frame(width: iconSize, height: iconSize).accessibilityHidden(true)
            }
            Text(context.title).multilineTextAlignment(.leading)
        }
    }
}
