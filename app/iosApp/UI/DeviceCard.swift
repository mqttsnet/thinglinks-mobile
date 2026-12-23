import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct DeviceCard: View {
    let name: String
    let product: String?
    let status: ConnectStatus
    /// 不传时不能点击，也不显示箭头
    var press: (() -> Void)?

    var body: some View {
        TLCard {
            TLListRow(name, detail: product, press: press) {
                TLIcon.chip.image.foregroundStyle(Color.brand).accessibilityHidden(true)
            } trailing: {
                HStack(spacing: TLSize.space1) {
                    Circle().fill(status == .online ? Color.okDot : .mutedDot).frame(width: 8, height: 8)
                    Text(statusText).font(.footnote).foregroundStyle(Color.textSecondary)
                }
            }
        }
    }

    private var statusText: LocalizedStringKey {
        switch status {
        case .online: "device.status.online"
        case .offline: "device.status.offline"
        case .unconnected: "device.status.unconnected"
        case .unknown: "device.status.unknown"
        }
    }
}

#Preview {
    VStack {
        DeviceCard(name: "一号温室温湿度", product: "温湿度传感器", status: .online) {}
        DeviceCard(name: "东侧灌溉阀", product: nil, status: .offline)
    }
    .padding()
    .background(Color.surfacePage)
}
