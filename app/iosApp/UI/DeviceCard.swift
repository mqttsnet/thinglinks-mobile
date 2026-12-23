import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct DeviceCard: View {
    let name: String
    let product: String?
    let status: ConnectStatus
    var isGateway = false
    /// 不传时不能点击，也不显示箭头
    var press: (() -> Void)?

    var body: some View {
        TLCard {
            TLListRow(name, detail: product, press: press) {
                IconBadge(isGateway ? .gateway : .chip)
            } trailing: {
                ConnectionDot(status: status)
            }
        }
    }
}

extension DeviceCard {
    init(_ device: SpaceDevice, press: (() -> Void)? = nil) {
        self.init(name: device.displayName, product: device.productName, status: device.connectStatus, isGateway: device.isGateway, press: press)
    }
}

#Preview {
    VStack {
        DeviceCard(name: "一号温室温湿度", product: "温湿度传感器", status: .online) {}
        DeviceCard(name: "东侧灌溉阀", product: nil, status: .offline)
        DeviceCard(name: "泵房网关", product: "网关", status: .unconnected, isGateway: true)
    }
    .padding()
    .background(Color.surfacePage)
}
