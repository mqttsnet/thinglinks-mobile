import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 按权限显示的操作。没有资源权限时不显示；空间身份不够时带小锁，点了只说明原因
struct Guarded<Content: View>: View {
    private enum Need {
        case resource(AppResource)
        case action(SpaceAction, SpaceRole)
        case member(SpaceAction, SpaceRole, target: SpaceRole)
    }

    private let need: Need
    private let action: () -> Void
    private let content: (_ locked: Bool, _ press: @escaping () -> Void) -> Content
    @Environment(\.access) private var access
    @Environment(Navigator.self) private var navigator: Navigator?

    /// 只看资源权限
    init(_ resource: AppResource, @ViewBuilder content: @escaping () -> Content) {
        need = .resource(resource)
        action = {}
        self.content = { _, _ in content() }
    }

    /// 还要看空间身份。内容用 `locked` 决定要不要显示小锁，点击时调用 `press`
    /// - Parameter role: 我在这个空间里的身份
    init(_ action: SpaceAction, as role: SpaceRole, perform: @escaping () -> Void, @ViewBuilder content: @escaping (_ locked: Bool, _ press: @escaping () -> Void) -> Content) {
        need = .action(action, role)
        self.action = perform
        self.content = content
    }

    /// 对某个成员的操作
    init(
        _ action: SpaceAction,
        as role: SpaceRole,
        to target: SpaceRole,
        perform: @escaping () -> Void,
        @ViewBuilder content: @escaping (_ locked: Bool, _ press: @escaping () -> Void) -> Content
    ) {
        need = .member(action, role, target: target)
        self.action = perform
        self.content = content
    }

    var body: some View {
        if permission != .hidden {
            if let reason = permission.reason {
                content(true) { navigator?.toast = reason }.accessibilityHint(reason)
            } else {
                content(false, action)
            }
        }
    }

    private var permission: Permission {
        switch need {
        case let .resource(resource): access.has(resource) ? .granted : .hidden
        case let .action(action, role): access.check(action, as: role)
        case let .member(action, role, target): access.checkMember(action, as: role, to: target)
        }
    }
}

/// 文字按钮的名称，不能操作时前面有小锁
struct GuardedText: View {
    let title: LocalizedStringKey
    let locked: Bool
    @ScaledMetric(relativeTo: .subheadline) private var iconSize = 14

    init(_ title: LocalizedStringKey, locked: Bool) {
        self.title = title
        self.locked = locked
    }

    var body: some View {
        HStack(spacing: TLSize.space1) {
            if locked { TLIcon.lock.image.resizable().frame(width: iconSize, height: iconSize).accessibilityHidden(true) }
            Text(title)
        }
    }
}

private struct Samples: View {
    let role: SpaceRole

    var body: some View {
        TLCard {
            Guarded(.edit, as: role, perform: {}) { locked, press in
                Button(action: press) { ActionRow(icon: .edit, title: "space.device.edit", locked: locked) }.buttonStyle(.plain)
            }
            HStack {
                Guarded(.edit, as: role, perform: {}) { locked, press in
                    Button(action: press) { GuardedText("room.manage", locked: locked) }
                }
                Guarded(.manageMembers, as: role, perform: {}) { locked, press in
                    Button(action: press) { GuardedText("space.invite.action", locked: locked) }.buttonStyle(.chip)
                }
            }
            Guarded(.bindDevice, as: role, perform: {}) { locked, press in
                TLButton("没有资源权限，不显示", icon: locked ? .lock : nil, press: press)
            }
        }
        .environment(\.access, Access(codes: [AppResource.spaceEdit.code, AppResource.spaceMember.code]))
    }
}

#Preview("可以操作") { Samples(role: .admin) }
#Preview("身份不够") { Samples(role: .member) }
