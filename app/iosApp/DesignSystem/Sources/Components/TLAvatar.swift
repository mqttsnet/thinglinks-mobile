import SwiftUI

/// 用名称第一个字代替头像。只作装饰，名称要另外显示，读屏时跳过
public struct TLAvatar: View {
    public enum Size: CGFloat, Sendable { case s = 28, m = 40, l = 56 }

    private let name: String
    private let size: Size
    @Environment(\.cardTone) private var cardTone

    public init(_ name: String, size: Size = .m) {
        self.name = name
        self.size = size
    }

    public var body: some View {
        Text(name.trimmingCharacters(in: .whitespaces).prefix(1))
            // 外框大小固定，文字不随系统字号变化
            .font(.system(size: size.rawValue * 0.42, weight: .semibold))
            .foregroundStyle(cardTone == .hero ? Color.heroEnd : .brand)
            .frame(width: size.rawValue, height: size.rawValue)
            .background(cardTone == .hero ? Color.brandOn : .brandSoft, in: .circle)
            .accessibilityHidden(true)
    }
}

#Preview {
    HStack {
        TLAvatar("小禾", size: .s)
        TLAvatar("小禾")
        TLAvatar("Alice", size: .l)
    }
}
