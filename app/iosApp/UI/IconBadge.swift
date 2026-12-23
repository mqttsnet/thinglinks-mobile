import DesignSystem
import SwiftUI

/// 圆底图标，放在卡片和列表行的开头。只作装饰，读屏时跳过
struct IconBadge: View {
    let icon: TLIcon

    init(_ icon: TLIcon) {
        self.icon = icon
    }

    var body: some View {
        icon.image
            .resizable()
            .frame(width: 22, height: 22)
            .foregroundStyle(Color.brand)
            .frame(width: 40, height: 40)
            .background(Color.brandSoft, in: .circle)
            .accessibilityHidden(true)
    }
}

#Preview { IconBadge(.gateway) }
