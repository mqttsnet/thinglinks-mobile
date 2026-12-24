import SwiftUI

/// 角色、状态这类小标签
public struct TLTag: View {
    public enum Tone: Sendable { case neutral, brand, ok, warn, danger }

    private let text: String
    private let tone: Tone
    @Environment(\.cardTone) private var cardTone

    public init(_ text: String, tone: Tone = .neutral) {
        self.text = text
        self.tone = tone
    }

    public var body: some View {
        Text(text)
            .font(.caption.weight(.medium))
            .lineLimit(isWord ? 1 : nil)
            .minimumScaleFactor(0.5)
            .foregroundStyle(foreground)
            .padding(.horizontal, TLSize.space2)
            .padding(.vertical, 3)
            .background(background, in: .capsule)
    }

    /// 只有一个英文单词时宁可缩小，也不从中间断开
    private var isWord: Bool { text.allSatisfy { $0.isASCII && !$0.isWhitespace } }

    private var foreground: Color {
        if cardTone == .hero { return .heroEnd }
        return switch tone {
        case .neutral: .textSecondary
        case .brand: .brand
        case .ok: .okText
        case .warn: .warnText
        case .danger: .dangerText
        }
    }

    private var background: Color {
        if cardTone == .hero { return .brandOn }
        return switch tone {
        case .neutral: .surfaceInset
        case .brand: cardTone == .tint ? .surfaceCard : .brandSoft
        case .ok: .okSoft
        case .warn: cardTone == .warn ? .surfaceCard : .warnSoft
        case .danger: .dangerSoft
        }
    }
}

#Preview {
    HStack {
        TLTag("成员")
        TLTag("所有者", tone: .brand)
        TLTag("已绑定", tone: .ok)
        TLTag("已停用", tone: .warn)
        TLTag("严重", tone: .danger)
    }
    .padding()
}
