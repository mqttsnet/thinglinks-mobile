import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 成员的头像、昵称和角色，后面可以放操作菜单
struct MemberRow<Actions: View>: View {
    let name: String
    let role: SpaceRole
    var isMe = false
    @ViewBuilder let actions: Actions

    var body: some View {
        HStack(spacing: TLSize.space3) {
            TLAvatar(name)
            AdaptiveStack(spacing: TLSize.space2) {
                Text(name)
                if isMe { TLTag(String(localized: "space.member.me")) }
                Spacer(minLength: 0)
                TLTag(role.title, tone: role.tone)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityElement(children: .combine)
            actions
        }
        .padding(.horizontal, TLSize.space4)
        .padding(.vertical, TLSize.space2)
        .frame(minHeight: 60)
    }
}

extension SpaceRole {
    var title: String {
        switch self {
        case .member: String(localized: "space.role.member")
        case .admin: String(localized: "space.role.admin")
        case .owner: String(localized: "space.role.owner")
        case .unknown: String(localized: "space.role.unknown")
        }
    }

    var tone: TLTag.Tone {
        switch self {
        case .owner: .brand
        case .admin: .ok
        case .member, .unknown: .neutral
        }
    }
}

#Preview {
    TLCard {
        MemberRow(name: "小禾", role: .owner, isMe: true) {}
        MemberRow(name: "阿泽", role: .member) { Button("移除成员", role: .destructive) {} }
    }
}
