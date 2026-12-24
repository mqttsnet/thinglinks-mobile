// 由 design/build.mjs 生成，不要手改
import SwiftUI
import UIKit

public extension Color {
    static let brand = Color(light: 0x007A6E, dark: 0x4FD1C2)
    static let brandFill = Color(light: 0x00857A, dark: 0x00857A)
    static let brandSoft = Color(light: 0xE0F4F1, dark: 0x0F302C)
    static let brandOn = Color(light: 0xFFFFFF, dark: 0xFFFFFF)
    static let logo = Color(light: 0x0052D9, dark: 0x7AA9FF)
    static let heroStart = Color(light: 0x00857A, dark: 0x0B6F66)
    static let heroEnd = Color(light: 0x00695F, dark: 0x07463F)
    static let accent = Color(light: 0xFB9678, dark: 0xFB9678)
    static let accentSoft = Color(light: 0xFDEEE8, dark: 0x3A231B)
    static let surfacePage = Color(light: 0xF4F6F8, dark: 0x0A0C0F)
    static let surfaceCard = Color(light: 0xFFFFFF, dark: 0x161A1F)
    static let surfaceInset = Color(light: 0xF4F6F8, dark: 0x20252B)
    static let surfaceTrack = Color(light: 0xE5EAEF, dark: 0x2B3238)
    static let textPrimary = Color(light: 0x11142D, dark: 0xF2F5F7)
    static let textSecondary = Color(light: 0x5C6470, dark: 0xA5AEB8)
    static let textTertiary = Color(light: 0x686F7A, dark: 0x868E98)
    static let overlay = Color(light: 0x000000, dark: 0x000000)
    static let border = Color(light: 0xE5EAEF, dark: 0x262C31)
    static let okText = Color(light: 0x1F7A2E, dark: 0x6FD07E)
    static let okDot = Color(light: 0x2FB344, dark: 0x3FBF55)
    static let okSoft = Color(light: 0xE8F7EA, dark: 0x14301A)
    static let warnText = Color(light: 0x935200, dark: 0xF5B553)
    static let warnDot = Color(light: 0xFFAE1F, dark: 0xEEA02A)
    static let warnSoft = Color(light: 0xFEF5E5, dark: 0x36270D)
    static let dangerText = Color(light: 0xC92A25, dark: 0xFF8680)
    static let dangerDot = Color(light: 0xF94D4D, dark: 0xF0544D)
    static let dangerSoft = Color(light: 0xFDEDE8, dark: 0x3D1817)
    static let mutedDot = Color(light: 0xA5ADBB, dark: 0x667084)
    static let illustrationMid = Color(light: 0x86C5BF, dark: 0x2F6F68)
    static let chartPrimary = Color(light: 0x0AA394, dark: 0x2FBFB0)
    static let chartSecondary = Color(light: 0xFB9678, dark: 0xFB9678)

    private init(light: Int, dark: Int) {
        self.init(uiColor: UIColor { traits in
            let rgb = traits.userInterfaceStyle == .dark ? dark : light
            return UIColor(red: CGFloat(rgb >> 16 & 0xFF) / 255, green: CGFloat(rgb >> 8 & 0xFF) / 255, blue: CGFloat(rgb & 0xFF) / 255, alpha: 1)
        })
    }
}

public enum TLSize {
    public static let space1: CGFloat = 4
    public static let space2: CGFloat = 8
    public static let space3: CGFloat = 12
    public static let space4: CGFloat = 16
    public static let space5: CGFloat = 20
    public static let space6: CGFloat = 24
    public static let space8: CGFloat = 32
    public static let radiusS: CGFloat = 10
    public static let radiusM: CGFloat = 14
    public static let radiusL: CGFloat = 20
    public static let radiusXl: CGFloat = 28
}

public enum TLMotion {
    public static let page = Animation.spring(response: 0.38, dampingFraction: 1)
    public static let sheet = Animation.spring(response: 0.4, dampingFraction: 1)
    public static let control = Animation.spring(response: 0.3, dampingFraction: 1)
    public static let bounce = Animation.spring(response: 0.34, dampingFraction: 0.82)
}
