@preconcurrency import Shared
import SwiftUI

/// 全部可以跳转的页面。业务目录之间不互相引用，都从这里打开
enum Route: Hashable, Identifiable {
    case tenants
    case joinTenant
    case space(id: String)
    case createSpace
    case editSpace(SpaceDetail)
    case joinSpace
    case inviteToSpace(id: String, role: SpaceRole)

    var id: Self { self }

    @MainActor @ViewBuilder
    var screen: some View {
        switch self {
        case .tenants: TenantListScreen()
        case .joinTenant: JoinTenantScreen()
        case let .space(id): SpaceDetailScreen(id: id)
        case .createSpace: SpaceFormScreen(space: nil)
        case let .editSpace(space): SpaceFormScreen(space: space)
        case .joinSpace: SpaceJoinScreen()
        case let .inviteToSpace(id, role): SpaceInviteScreen(id: id, role: role)
        }
    }
}
