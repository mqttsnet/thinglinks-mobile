import SwiftUI

/// 首次加载时的占位。300 毫秒内加载好的不出现，避免闪一下
public struct TLSkeleton: View {
    public enum Shape: Sendable { case text, card, circle }

    private let shape: Shape
    private let rows: Int
    @State private var visible = false
    @State private var dimmed = false
    @ScaledMetric(relativeTo: .body) private var line: CGFloat = 16
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.cardTone) private var cardTone

    /// - Parameter rows: 几行文字，或者几张卡片
    public init(_ shape: Shape = .text, rows: Int = 3) {
        self.shape = shape
        self.rows = rows
    }

    public var body: some View {
        content
            .opacity(visible ? dimmed ? 0.5 : 1 : 0)
            // 位置先占住，出现时页面不会跳
            .accessibilityElement()
            .accessibilityLabel(Text("state.loading", bundle: .module))
            .accessibilityHidden(!visible)
            .task {
                try? await Task.sleep(for: .milliseconds(300))
                guard !Task.isCancelled else { return }
                visible = true
                guard !reduceMotion else { return }
                withAnimation(.easeInOut(duration: 1.2).repeatForever(autoreverses: true)) { dimmed = true }
            }
    }

    @ViewBuilder
    private var content: some View {
        let color = cardTone == .hero ? Color.brandOn.opacity(0.3) : .surfaceTrack
        switch shape {
        case .circle: Circle().fill(color).frame(width: 40, height: 40)
        case .card:
            VStack(spacing: TLSize.space3) {
                ForEach(0 ..< rows, id: \.self) { _ in
                    RoundedRectangle(cornerRadius: TLSize.radiusL, style: .continuous).fill(color).frame(height: 104)
                }
            }
        case .text:
            VStack(alignment: .leading, spacing: TLSize.space3) {
                ForEach(0 ..< rows, id: \.self) { row in
                    RoundedRectangle(cornerRadius: 4, style: .continuous)
                        .fill(color)
                        .frame(height: line)
                        // 最后一行短一些，像一段文字
                        .scaleEffect(x: row > 0 && row == rows - 1 ? 0.6 : 1, anchor: .leading)
                }
            }
        }
    }
}

private struct Samples: View {
    var body: some View {
        VStack(spacing: TLSize.space5) {
            HStack(spacing: TLSize.space3) {
                TLSkeleton(.circle)
                TLSkeleton(.text, rows: 2)
            }
            TLSkeleton(.card, rows: 2)
            TLCard(tone: .hero) { TLSkeleton(.text).padding() }
        }
        .padding()
        .background(Color.surfacePage)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
