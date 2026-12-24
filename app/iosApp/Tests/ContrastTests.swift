import DesignSystem
import SwiftUI
import Testing

/// 文字和背景的对比度。按设计变量直接算，比审查时按截图算准：截图里重叠、被盖住的文字会误报
@Suite("对比度")
@MainActor
struct ContrastTests {
    @Test("正文和背景至少 4.5", arguments: [ColorScheme.light, .dark])
    func text(scheme: ColorScheme) {
        // 确认取到的是这个模式的颜色
        #expect((luminance(.surfacePage, scheme) < 0.1) == (scheme == .dark))
        let pairs: [(String, Color, [Color])] = [
            ("主要文字", .textPrimary, [.surfacePage, .surfaceCard, .surfaceInset, .brandSoft, .warnSoft]),
            ("次要文字", .textSecondary, [.surfacePage, .surfaceCard, .surfaceInset, .brandSoft, .warnSoft]),
            ("占位文字", .textTertiary, [.surfacePage, .surfaceCard, .surfaceInset]),
            ("主色文字", .brand, [.surfacePage, .surfaceCard, .surfaceInset, .brandSoft]),
            ("主要按钮", .brandOn, [.brandFill, .heroEnd]),
            ("正常", .okText, [.okSoft]),
            ("注意", .warnText, [.warnSoft]),
            ("危险", .dangerText, [.dangerSoft, .surfaceCard]),
        ]
        for (name, text, backgrounds) in pairs {
            for background in backgrounds {
                let ratio = contrast(text, background, scheme)
                #expect(ratio >= 4.5, "\(name)只有 \(ratio)")
            }
        }
    }

    private func contrast(_ first: Color, _ second: Color, _ scheme: ColorScheme) -> Double {
        let values = [luminance(first, scheme), luminance(second, scheme)].sorted()
        return (values[1] + 0.05) / (values[0] + 0.05)
    }

    /// WCAG 的相对亮度
    private func luminance(_ color: Color, _ scheme: ColorScheme) -> Double {
        var environment = EnvironmentValues()
        environment.colorScheme = scheme
        let color = color.resolve(in: environment)
        return 0.2126 * Double(color.linearRed) + 0.7152 * Double(color.linearGreen) + 0.0722 * Double(color.linearBlue)
    }
}
