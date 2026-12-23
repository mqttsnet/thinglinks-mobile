import SwiftUI

public enum TLCardTone: Sendable {
    /// 普通卡
    case plain
    /// 重点卡，每屏最多一张。里面的文字和图标自动变白
    case hero
    /// 提示卡
    case tint
    /// 要注意的提示卡
    case warn
}

public struct TLCard<Content: View>: View {
    private let tone: TLCardTone
    private let content: Content

    public init(tone: TLCardTone = .plain, @ViewBuilder content: () -> Content) {
        self.tone = tone
        self.content = content()
    }

    public var body: some View {
        VStack(spacing: 0) { content }
            .frame(maxWidth: .infinity)
            .foregroundStyle(.labelPrimary)
            .background { background }
            .clipShape(shape)
            .background {
                // 阴影不能被裁掉，所以单独画一层。提示卡没有阴影
                if tone == .plain || tone == .hero {
                    shape.fill(Color.surfaceCard).shadow(color: .black.opacity(0.06), radius: 12, y: 4)
                }
            }
            .environment(\.cardTone, tone)
    }

    private var shape: RoundedRectangle { RoundedRectangle(cornerRadius: TLSize.radiusL, style: .continuous) }

    @ViewBuilder
    private var background: some View {
        switch tone {
        case .plain: Color.surfaceCard
        case .tint: Color.brandSoft
        case .warn: Color.warnSoft
        case .hero:
            LinearGradient(colors: [.heroStart, .heroEnd], startPoint: .topLeading, endPoint: .bottomTrailing)
                .overlay(alignment: .topTrailing) {
                    Circle().fill(Color.brandOn.opacity(0.06)).frame(width: 150, height: 150).offset(x: 34, y: -46)
                }
        }
    }
}

extension EnvironmentValues {
    @Entry var cardTone = TLCardTone.plain
}

#Preview {
    VStack(spacing: TLSize.space3) {
        TLCard(tone: .hero) {
            TLListRow("青禾农业", detail: "138****0000", press: {})
            HStack {
                TLTag("默认")
                TLButton("在首页显示") {}
                TLButton("设为默认", variant: .secondary) {}
            }
            .padding()
        }
        TLCard { TLListRow("客厅", detail: "3 台设备") }
        TLCard(tone: .tint) { TLListRow("把常看的设备放到这里") }
        TLCard(tone: .warn) { TLListRow("还没有开通 App 功能", detail: "请联系企业管理员") }
    }
    .padding()
    .background(Color.surfacePage)
}
