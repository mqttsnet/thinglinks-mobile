import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 设备的连接状态：圆点加文字，不只靠颜色区分
struct ConnectionDot: View {
    let status: ConnectStatus

    var body: some View {
        HStack(spacing: TLSize.space1) {
            StatusDot(status: status)
            Text(title).font(.footnote).foregroundStyle(.labelSecondary)
        }
    }

    private var title: LocalizedStringKey {
        switch status {
        case .online: "device.status.online"
        case .offline: "device.status.offline"
        case .unconnected: "device.status.unconnected"
        case .unknown: "device.status.unknown"
        }
    }
}

/// 连接状态的圆点。从来没有连接过的设备是空心的
struct StatusDot: View {
    let status: ConnectStatus

    var body: some View {
        Group {
            switch status {
            case .online: Circle().fill(Color.okDot)
            case .offline: Circle().fill(Color.mutedDot)
            case .unconnected, .unknown: Circle().strokeBorder(Color.mutedDot, lineWidth: 1.5)
            }
        }
        .frame(width: 8, height: 8)
        .accessibilityHidden(true)
    }
}

#Preview {
    VStack { ForEach([ConnectStatus.online, .offline, .unconnected, .unknown], id: \.self) { ConnectionDot(status: $0) } }
}
