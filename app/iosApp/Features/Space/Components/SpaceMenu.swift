import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 离开空间的两种方式
enum SpaceExit {
    case leave, delete

    var title: String {
        switch self {
        case .leave: String(localized: "space.leave")
        case .delete: String(localized: "space.delete")
        }
    }

    var confirmation: String {
        switch self {
        case .leave: String(localized: "space.leave.confirm")
        case .delete: String(localized: "space.delete.confirm")
        }
    }
}

/// 空间详情右上角的菜单。一项都不能用时不显示
struct SpaceMenu: View {
    let check: (SpaceAction) -> Permission
    let deny: (String) -> Void
    let edit: () -> Void
    let transfer: () -> Void
    let exit: (SpaceExit) -> Void

    var body: some View {
        if [SpaceAction.edit, .transfer, .delete, .leave].contains(where: { check($0) != .hidden }) {
            Menu {
                PermissionButton(permission: check(.edit), deny: deny, action: edit) {
                    Label { Text("space.edit.title") } icon: { TLIcon.edit.image }
                }
                PermissionButton(permission: check(.transfer), deny: deny, action: transfer) {
                    Label { Text("space.transfer.title") } icon: { TLIcon.key.image }
                }
                PermissionButton(permission: check(.leave), role: .destructive, deny: deny, action: { exit(.leave) }) {
                    Label { Text("space.leave") } icon: { TLIcon.logOut.image }
                }
                PermissionButton(permission: check(.delete), role: .destructive, deny: deny, action: { exit(.delete) }) {
                    Label { Text("space.delete") } icon: { TLIcon.trash.image }
                }
            } label: {
                Label { Text("common.more") } icon: { TLIcon.more.image }
            }
        }
    }
}
