@preconcurrency import Shared
import SwiftUI

extension EnvironmentValues {
    /// 当前企业里的权限。按钮用 `Guarded`，只有要决定整块内容显示不显示时才直接用它
    @Entry var access: Access?
}

/// 权限还没有取得时，一律当作没有
extension Access? {
    func has(_ resource: AppResource) -> Bool {
        self?.has(resource: resource) ?? false
    }

    /// - Parameter role: 我在这个空间里的身份
    func check(_ action: SpaceAction, as role: SpaceRole) -> Permission {
        self?.check(action: action, role: role) ?? .hidden
    }

    /// 对某个成员的操作
    func checkMember(_ action: SpaceAction, as role: SpaceRole, to target: SpaceRole) -> Permission {
        self?.checkMember(action: action, role: role, target: target) ?? .hidden
    }
}

extension Permission {
    /// 空间身份不够时的说明，其他情况没有
    var reason: String? {
        switch self {
        case .needsAdmin: String(localized: "space.permission.needsAdmin")
        case .needsOwner: String(localized: "space.permission.needsOwner")
        case .granted, .hidden: nil
        }
    }
}
