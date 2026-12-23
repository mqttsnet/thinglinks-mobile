import SwiftUI

/// 文字和图标的颜色，放进重点卡时自动变白
public struct TLLabelStyle: ShapeStyle {
    let color: Color

    public func resolve(in environment: EnvironmentValues) -> Color {
        environment.cardTone == .hero ? .brandOn : color
    }
}

public extension ShapeStyle where Self == TLLabelStyle {
    static var labelPrimary: Self { Self(color: .textPrimary) }
    static var labelSecondary: Self { Self(color: .textSecondary) }
    static var labelTertiary: Self { Self(color: .textTertiary) }
    static var labelBrand: Self { Self(color: .brand) }
}
