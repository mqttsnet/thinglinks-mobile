import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 成员的昵称和角色，后面可以放操作菜单
struct MemberRow<Actions: View>: View {
    let name: String
    let role: SpaceRole
    @ViewBuilder let actions: Actions

    var body: some View {
        HStack(spacing: TLSize.space3) {
            VStack(alignment: .leading, spacing: 2) {
                Text(name)
                Text(role.title).font(.footnote).foregroundStyle(Color.textSecondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityElement(children: .combine)
            actions
        }
        .frame(minHeight: 44)
    }
}

extension SpaceRole {
    var title: LocalizedStringKey {
        switch self {
        case .member: "space.role.member"
        case .admin: "space.role.admin"
        case .owner: "space.role.owner"
        case .unknown: "space.role.unknown"
        }
    }
}

#Preview {
    List {
        MemberRow(name: "小禾", role: .owner) {}
        MemberRow(name: "阿泽", role: .member) { Button("移除成员", role: .destructive) {} }
    }
}
