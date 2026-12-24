@preconcurrency import Shared
import SwiftUI

/// 全部可以跳转的页面。业务目录之间不互相引用，都从这里打开
enum Route: Hashable, Identifiable {
    // 平台菜单对应的页面，在 MenuPages 登记
    case home
    case devices
    case alarms
    case spaces

    case tenants
    case joinTenant
    case about
    case licenses
    case license(License)

    case createSpace
    case scan
    case joinSpace
    case invitation(token: String)
    case editFavorites(space: String)

    case space(id: String)
    case editSpace(SpaceDetail)
    case members(space: String)
    case inviteToSpace(SpaceDetail)
    case transferSpace(id: String)
    case rooms(space: String)
    case room(space: String, id: String)
    case createRoom(space: String)
    case renameRoom(space: String, room: SpaceRoom)
    case device(space: String, id: String)
    case editDevice(space: SpaceDetail, device: SpaceDevice)
    case bindDevices(space: String)

    var id: Self { self }

    /// 空间不存在或退出空间后，这些页面都要关掉
    var isInSpace: Bool {
        switch self {
        case .home, .devices, .alarms, .spaces, .tenants, .joinTenant, .about, .licenses, .license, .createSpace, .scan, .joinSpace, .invitation, .editFavorites: false
        case .space, .editSpace, .members, .inviteToSpace, .transferSpace, .rooms, .room, .createRoom, .renameRoom, .device, .editDevice, .bindDevices: true
        }
    }

    /// 加入空间的各个步骤
    var isJoining: Bool {
        switch self {
        case .scan, .joinSpace, .invitation: true
        default: false
        }
    }

    @MainActor @ViewBuilder
    var screen: some View {
        switch self {
        case .home: HomeScreen()
        case .devices: DeviceListScreen()
        case .alarms: AlarmListScreen()
        case .spaces: SpaceListScreen()
        case .tenants: TenantListScreen()
        case .joinTenant: JoinTenantScreen()
        case .about: AboutScreen()
        case .licenses: LicenseListScreen()
        case let .license(license): LicenseScreen(license: license)
        case .createSpace: SpaceFormScreen(space: nil)
        case .scan: ScanScreen()
        case .joinSpace: SpaceJoinScreen()
        case let .invitation(token): SpaceInvitationScreen(token: token)
        case let .editFavorites(space): FavoritesEditScreen(space: space)
        case let .space(id): SpaceDetailScreen(id: id)
        case let .editSpace(space): SpaceFormScreen(space: space)
        case let .members(space): SpaceMembersScreen(space: space)
        case let .inviteToSpace(space): SpaceInviteScreen(space: space)
        case let .transferSpace(id): SpaceTransferScreen(space: id)
        case let .rooms(space): RoomManageScreen(space: space)
        case let .room(space, id): RoomDevicesScreen(space: space, id: id)
        case let .createRoom(space): RoomFormScreen(space: space, room: nil)
        case let .renameRoom(space, room): RoomFormScreen(space: space, room: room)
        case let .device(space, id): SpaceDeviceScreen(space: space, id: id)
        case let .editDevice(space, device): SpaceDeviceFormScreen(space: space, device: device)
        case let .bindDevices(space): BindDevicesScreen(space: space)
        }
    }
}
