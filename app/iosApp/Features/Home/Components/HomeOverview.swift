import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 首页概览：在线数、总数和三种状态的比例
struct HomeOverview: View {
    let devices: [SpaceDevice]

    var body: some View {
        TLCard {
            VStack(alignment: .leading, spacing: TLSize.space3) {
                AdaptiveStack(spacing: TLSize.space2) {
                    Text(online).frame(maxWidth: .infinity, alignment: .leading)
                    Text("home.overview.total \(devices.count)").font(.footnote).foregroundStyle(.labelSecondary)
                }
                ShareBar(parts: parts.map { ($0.status, count($0.status)) }, total: devices.count)
                AdaptiveStack(spacing: TLSize.space4) {
                    ForEach(parts, id: \.status) { part in
                        HStack(spacing: TLSize.space1) {
                            StatusDot(status: part.status)
                            Text(part.legend(count(part.status))).font(.footnote).foregroundStyle(.labelSecondary)
                        }
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(TLSize.space4)
        }
        .accessibilityElement(children: .combine)
    }

    /// 大字只给读数，后面的文字用正文字号
    private var online: AttributedString {
        let number = count(.online)
        var text = AttributedString(String(localized: "home.overview.online \(number)"))
        text.font = .subheadline
        if let range = text.range(of: "\(number)") { text[range].font = .largeTitle.bold().monospacedDigit() }
        return text
    }

    private let parts: [(status: ConnectStatus, legend: (Int) -> LocalizedStringKey)] = [
        (.online, { "home.overview.legend.online \($0)" }),
        (.offline, { "home.overview.legend.offline \($0)" }),
        (.unconnected, { "home.overview.legend.unconnected \($0)" }),
    ]

    private func count(_ status: ConnectStatus) -> Int { devices.count { $0.connectStatus == status } }
}

/// 按数量分段的横条。状态未知的设备不算在三段里，露出底色
private struct ShareBar: View {
    let parts: [(status: ConnectStatus, count: Int)]
    let total: Int

    var body: some View {
        GeometryReader { proxy in
            let shown = parts.filter { $0.count > 0 }
            let gap: CGFloat = 2
            let width = proxy.size.width - gap * CGFloat(max(shown.count - 1, 0))
            HStack(spacing: gap) {
                ForEach(shown, id: \.status) { part in
                    segment(part.status).frame(width: width * CGFloat(part.count) / CGFloat(max(total, 1)))
                }
            }
        }
        .frame(height: 8)
        .background(Color.surfaceTrack.opacity(parts.reduce(0) { $0 + $1.count } < total ? 1 : 0), in: .capsule)
        .accessibilityHidden(true)
    }

    @ViewBuilder
    private func segment(_ status: ConnectStatus) -> some View {
        switch status {
        case .online: Capsule().fill(Color.okDot)
        case .offline: Capsule().fill(Color.mutedDot)
        case .unconnected, .unknown: Capsule().strokeBorder(Color.mutedDot, lineWidth: 1.5)
        }
    }
}
