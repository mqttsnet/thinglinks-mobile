package com.mqttsnet.thinglinks.feature.space

/** 空间里能做的事。规则由 contracts/cases/space-access.json 约束，服务端会再判断一次。 */
public enum class SpaceAction {
    /** 查看、控制设备，处理告警 */
    USE_DEVICES,

    /** 绑定、解绑、改名、分配房间，修改空间资料 */
    MANAGE_DEVICES,

    /** 邀请和移除成员 */
    MANAGE_MEMBERS,

    /** 任命和撤销管理员 */
    ASSIGN_ADMIN,
    TRANSFER,
    DELETE,
    LEAVE,
}

/** 我在空间里的角色。服务端以后新增取值时落到 [UNKNOWN]，只能查看，不能管理。 */
public enum class SpaceRole {
    MEMBER, ADMIN, OWNER, UNKNOWN;

    public fun can(action: SpaceAction): Boolean = when (action) {
        SpaceAction.USE_DEVICES -> this != UNKNOWN
        SpaceAction.MANAGE_DEVICES, SpaceAction.MANAGE_MEMBERS -> this == ADMIN || this == OWNER
        SpaceAction.ASSIGN_ADMIN, SpaceAction.TRANSFER, SpaceAction.DELETE -> this == OWNER
        // 所有者要先转让才能退出，否则空间没有人管理
        SpaceAction.LEAVE -> this == MEMBER || this == ADMIN
    }

    public companion object {
        public fun of(value: Int?): SpaceRole = when (value) {
            0 -> MEMBER
            1 -> ADMIN
            2 -> OWNER
            else -> UNKNOWN
        }
    }
}
