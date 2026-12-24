import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 空间详情的重点卡：缩略图、名称、角色和三个数字
struct SpaceHeader: View {
    let space: SpaceDetail
    let onHome: Bool
    /// 没有首页时为 nil，不显示
    let showOnHome: (() -> Void)?

    var body: some View {
        TLCard(tone: .hero) {
            VStack(alignment: .leading, spacing: TLSize.space4) {
                AdaptiveStack(spacing: TLSize.space3) {
                    SpaceThumb()
                    VStack(alignment: .leading, spacing: 2) {
                        Text(space.spaceName).font(.title3.bold()).accessibilityAddTraits(.isHeader)
                        Text("space.detail.role \(space.role.title)").font(.footnote)
                        if let address = space.fullName, !address.isEmpty { Text(address).font(.footnote) }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                AdaptiveStack(spacing: TLSize.space3) {
                    count("\(space.devices.onlineCount)/\(space.devices.count)", "space.detail.online")
                    count("\(space.rooms.count)", "space.detail.rooms")
                    count("\(space.members.count)", "space.detail.members")
                }
                if let showOnHome {
                    if onHome {
                        Label { Text("space.list.onHome") } icon: {
                            TLIcon.home.image.resizable().frame(width: 18, height: 18)
                        }
                        .font(.footnote)
                    } else {
                        TLButton(String(localized: "space.detail.showOnHome"), press: showOnHome)
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(TLSize.space4)
        }
    }

    private func count(_ value: String, _ title: LocalizedStringKey) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(value).font(.title2.bold().monospacedDigit())
            Text(title).font(.caption)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
    }
}

/// 空间缩略图。插图是浅青底，放在白色圆角底上，重点卡里才看得清
struct SpaceThumb: View {
    var body: some View {
        TLIllustration.spaceThumb.image
            .resizable()
            .scaledToFit()
            .frame(width: 84, height: 63)
            .background(Color.surfaceCard, in: .rect(cornerRadius: TLSize.radiusM, style: .continuous))
    }
}
