import SwiftUI

/// 数量角标，也可以只显示圆点。圆点读屏会跳过，意思要由旁边的文字说明
public struct TLBadge: View {
    private let count: Int?
    @ScaledMetric(relativeTo: .caption2) private var height: CGFloat = 18

    /// 0 不显示，超过 99 显示“99+”
    public init(_ count: Int) {
        self.count = count
    }

    /// 只显示圆点
    public init() {
        count = nil
    }

    public var body: some View {
        if let count {
            if count > 0 {
                Text(verbatim: count > 99 ? "99+" : "\(count)")
                    .font(.caption2.weight(.semibold).monospacedDigit())
                    // 深色时底色变浅，文字跟着变深，两种都看得清
                    .foregroundStyle(Color.surfaceCard)
                    .padding(.horizontal, 5)
                    .frame(minWidth: height, minHeight: height)
                    .background(Color.dangerText, in: .capsule)
                    .fixedSize()
            }
        } else {
            Circle().fill(Color.dangerDot).frame(width: 8, height: 8).accessibilityHidden(true)
        }
    }
}

private struct Samples: View {
    var body: some View {
        HStack(spacing: TLSize.space3) {
            TLBadge(1)
            TLBadge(28)
            TLBadge(100)
            TLBadge()
            TLBadge(0)
        }
        .padding()
        .background(Color.surfaceCard)
    }
}

#Preview("浅色") { Samples() }
#Preview("深色") { Samples().preferredColorScheme(.dark) }
#Preview("最大字号") { Samples().dynamicTypeSize(.accessibility5) }
