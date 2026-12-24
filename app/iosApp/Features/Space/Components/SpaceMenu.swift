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
    let role: SpaceRole
    let edit: () -> Void
    let transfer: () -> Void
    let exit: (SpaceExit) -> Void

    @Environment(\.access) private var access

    var body: some View {
        if [SpaceAction.edit, .transfer, .delete, .leave].contains(where: { access.check($0, as: role) != .hidden }) {
            Menu {
                item(.edit, "space.edit.title", icon: .edit, perform: edit)
                item(.transfer, "space.transfer.title", icon: .key, perform: transfer)
                item(.leave, "space.leave", icon: .logOut, role: .destructive) { exit(.leave) }
                item(.delete, "space.delete", icon: .trash, role: .destructive) { exit(.delete) }
            } label: {
                Label { Text("common.more") } icon: { TLIcon.more.image }
            }
        }
    }

    /// 菜单里只能有一个图标，不能操作时换成小锁
    private func item(_ action: SpaceAction, _ title: LocalizedStringKey, icon: TLIcon, role destructive: ButtonRole? = nil, perform: @escaping () -> Void) -> some View {
        Guarded(action, as: role, perform: perform) { locked, press in
            Button(role: locked ? nil : destructive, action: press) {
                Label { Text(title) } icon: { (locked ? .lock : icon).image }
            }
        }
    }
}
