@preconcurrency import Shared
import SwiftUI

/// 按权限显示的操作入口：没有资源权限时不显示；空间角色不够时保留入口，点了只说明原因
struct PermissionButton<Label: View>: View {
    let permission: Permission
    var role: ButtonRole?
    /// 说明原因，由页面弹出
    let deny: (String) -> Void
    let action: () -> Void
    @ViewBuilder let label: Label

    var body: some View {
        if permission != .hidden {
            Button(role: role) {
                if let reason = permission.reason { deny(reason) } else { action() }
            } label: { label }
        }
    }
}

extension Permission {
    /// 空间角色不够时的说明
    var reason: String? {
        switch self {
        case .needsAdmin: String(localized: "space.permission.needsAdmin")
        case .needsOwner: String(localized: "space.permission.needsOwner")
        case .granted, .hidden: nil
        }
    }
}
