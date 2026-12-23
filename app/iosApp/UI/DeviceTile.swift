import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 首页两列的设备卡片
struct DeviceTile: View {
    let name: String
    let status: ConnectStatus
    var isGateway = false
    let press: () -> Void
    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        Button(action: press) {
            TLCard {
                VStack(alignment: .leading, spacing: TLSize.space1) {
                    IconBadge(isGateway ? .gateway : .chip).padding(.bottom, TLSize.space2)
                    Text(name)
                        .font(.subheadline.weight(.semibold))
                        // 两列时留足两行，左右一样高；大字号是一列，不限制行数
                        .lineLimit(typeSize.isAccessibilitySize ? 1 ... 10 : 2 ... 2)
                        .multilineTextAlignment(.leading)
                    ConnectionDot(status: status)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(TLSize.space4)
            }
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
    }
}

#Preview {
    TileGrid {
        DeviceTile(name: "一号温室温湿度", status: .online) {}
        DeviceTile(name: "泵房网关", status: .offline, isGateway: true) {}
    }
    .padding()
    .background(Color.surfacePage)
}
