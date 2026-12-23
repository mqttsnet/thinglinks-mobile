import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 空间列表里的一张卡片
struct SpaceCard: View {
    let space: SpaceSummary
    /// 首页正在显示这个空间
    let onHome: Bool
    let press: () -> Void

    var body: some View {
        Button(action: press) {
            TLCard {
                AdaptiveStack(spacing: TLSize.space3) {
                    SpaceThumb()
                    VStack(alignment: .leading, spacing: TLSize.space1) {
                        HStack(spacing: TLSize.space1) {
                            Text(space.spaceName).font(.headline).multilineTextAlignment(.leading)
                            if onHome {
                                TLIcon.home.image.resizable().frame(width: 18, height: 18)
                                    .foregroundStyle(.labelBrand)
                                    .accessibilityLabel("space.list.onHome")
                            }
                        }
                        Text("space.list.detail \(Int(space.deviceCount)) \(Int(space.memberCount))")
                            .font(.footnote)
                            .foregroundStyle(.labelSecondary)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    TLTag(space.role.title, tone: space.role.tone)
                }
                .padding(TLSize.space4)
            }
        }
        .buttonStyle(.plain)
    }
}
