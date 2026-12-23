import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 叠放的成员头像和人数，点了进成员页，右侧可以放邀请
struct SpaceMembersCard<Action: View>: View {
    let members: [SpaceMember]
    let press: () -> Void
    @ViewBuilder let action: Action

    var body: some View {
        TLCard {
            HStack(spacing: TLSize.space3) {
                Button(action: press) {
                    AdaptiveStack(spacing: TLSize.space3) {
                        HStack(spacing: -TLSize.space2) {
                            ForEach(members.prefix(4), id: \.userId) { member in
                                TLAvatar(member.displayName, size: .s)
                                    .overlay { Circle().strokeBorder(Color.surfaceCard, lineWidth: 1.5) }
                            }
                        }
                        Text("space.detail.memberCount \(members.count)")
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .frame(minHeight: 44)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                action
            }
            .padding(.horizontal, TLSize.space4)
            .padding(.vertical, TLSize.space2)
        }
    }
}

extension SpaceMember {
    /// 没有设置昵称时用编号区分
    var displayName: String { nickName ?? userId }
}
