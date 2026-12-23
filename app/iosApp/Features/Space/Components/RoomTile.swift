import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 房间小卡片：名称、设备数和在线数
struct RoomTile: View {
    let name: String
    let devices: [SpaceDevice]
    let press: () -> Void

    var body: some View {
        Button(action: press) {
            TLCard {
                VStack(alignment: .leading, spacing: TLSize.space1) {
                    IconBadge(.door).padding(.bottom, TLSize.space2)
                    Text(name).font(.subheadline.weight(.semibold))
                    Text(summary).font(.footnote).foregroundStyle(.labelSecondary)
                }
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(TLSize.space4)
            }
        }
        .buttonStyle(.plain)
    }

    private var summary: LocalizedStringKey {
        devices.isEmpty ? "room.devices.empty" : "room.devices \(devices.count) \(devices.onlineCount)"
    }
}

#Preview {
    TileGrid { RoomTile(name: "泵房", devices: []) {} }.padding().background(Color.surfacePage)
}
