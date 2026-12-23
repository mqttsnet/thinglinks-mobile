import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 设备的基本信息
struct SpaceDeviceInfo: View {
    let device: SpaceDevice
    let gateway: String?
    let copy: () -> Void

    var body: some View {
        TLCard {
            AdaptiveStack(spacing: TLSize.space3) {
                IconBadge(device.isGateway ? .gateway : .chip)
                VStack(alignment: .leading, spacing: TLSize.space1) {
                    Text(device.displayName).font(.headline).accessibilityAddTraits(.isHeader)
                    ConnectionDot(status: device.connectStatus)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(TLSize.space4)
            if let product = device.productName { InfoRow("space.device.product", value: product) }
            InfoRow("space.device.identification", value: device.deviceIdentification) {
                Button(action: copy) {
                    Label { Text("common.copy") } icon: { TLIcon.copy.image.resizable().frame(width: 18, height: 18) }
                        .labelStyle(.iconOnly)
                        .foregroundStyle(.labelBrand)
                        .frame(width: 44, height: 44)
                        .contentShape(.rect)
                }
            }
            // 设置了别名时，原来的名称还要能查到
            if let alias = device.deviceAlias, !alias.isEmpty, let name = device.deviceName {
                InfoRow("space.device.originalName", value: name)
            }
            if let gateway { InfoRow("space.device.gateway", value: gateway) }
        }
        .padding(.bottom, TLSize.space1)
    }
}
