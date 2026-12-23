package com.mqttsnet.thinglinks.feature.access

import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.generated.AppResource

/** 空间里能做的事。[resource] 是要有的资源权限，[minimum] 是要有的空间角色。 */
public enum class SpaceAction(internal val resource: AppResource, internal val minimum: SpaceRole) {
    CONTROL_DEVICE(AppResource.DEVICE_CONTROL, SpaceRole.MEMBER),
    EDIT(AppResource.SPACE_EDIT, SpaceRole.ADMIN),
    CLAIM_DEVICE(AppResource.SPACE_CLAIM, SpaceRole.ADMIN),
    BIND_DEVICE(AppResource.SPACE_BIND, SpaceRole.ADMIN),
    UNBIND_DEVICE(AppResource.SPACE_UNBIND, SpaceRole.ADMIN),
    MANAGE_MEMBERS(AppResource.SPACE_MEMBER, SpaceRole.ADMIN),
    ASSIGN_ADMIN(AppResource.SPACE_MEMBER, SpaceRole.OWNER),
    TRANSFER(AppResource.SPACE_EDIT, SpaceRole.OWNER),
    DELETE(AppResource.SPACE_EDIT, SpaceRole.OWNER),

    /** 所有者要先转让才能退出，否则空间没有人管理 */
    LEAVE(AppResource.SPACE, SpaceRole.MEMBER),
    HANDLE_ALARM(AppResource.ALARM_HANDLE, SpaceRole.MEMBER),
}

public enum class Permission {
    GRANTED,

    /** 不显示入口 */
    HIDDEN,

    /** 保留入口，点了提示“需要空间管理员” */
    NEEDS_ADMIN,
    NEEDS_OWNER,
}

/** 当前用户在当前企业的权限。这里只决定界面怎么显示，服务端会再检查一次。 */
public class Access(private val codes: Set<String>) {
    /** 企业没有给他开通任何 App 功能 */
    public val isEmpty: Boolean get() = codes.isEmpty()

    public fun has(resource: AppResource): Boolean = resource.code in codes

    /** 规则由 contracts/cases/space-access.json 约束 */
    public fun check(action: SpaceAction, role: SpaceRole): Permission = when {
        !has(action.resource) -> Permission.HIDDEN
        action == SpaceAction.LEAVE && role == SpaceRole.OWNER -> Permission.HIDDEN
        role >= action.minimum -> Permission.GRANTED
        action.minimum == SpaceRole.OWNER -> Permission.NEEDS_OWNER
        action.minimum == SpaceRole.ADMIN -> Permission.NEEDS_ADMIN
        else -> Permission.HIDDEN
    }

    /** 能不能对某个成员做这件事：只能操作身份比自己低的成员，所有者要先转让。规则由 contracts/cases/member-access.json 约束 */
    public fun checkMember(action: SpaceAction, role: SpaceRole, target: SpaceRole): Permission {
        val permission = check(action, role)
        return when {
            target == SpaceRole.OWNER -> Permission.HIDDEN
            permission == Permission.GRANTED && target >= role -> Permission.NEEDS_OWNER
            else -> permission
        }
    }
}
