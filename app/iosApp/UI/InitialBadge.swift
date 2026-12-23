import DesignSystem
import SwiftUI

/// 企业名称的首字方块。只作装饰，读屏时跳过
struct InitialBadge: View {
    let name: String
    /// 放在重点卡里时反色
    var onHero = false

    var body: some View {
        Text(name.prefix(1))
            .font(.system(size: 18, weight: .semibold))
            .foregroundStyle(onHero ? Color.heroEnd : .brand)
            .frame(width: 44, height: 44)
            .background(onHero ? Color.brandOn : .brandSoft, in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
            .accessibilityHidden(true)
    }
}

#Preview {
    HStack {
        InitialBadge(name: "青禾农业")
        TLCard(tone: .hero) { InitialBadge(name: "青禾农业", onHero: true).padding() }
    }
}
