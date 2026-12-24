package com.mqttsnet.thinglinks.feature.space

/** 我在空间里的角色。服务端以后新增取值时落到 [UNKNOWN]，只能查看。 */
public enum class SpaceRole {
    UNKNOWN,
    MEMBER,
    ADMIN,
    OWNER,
    ;

    public companion object {
        public fun of(value: Int?): SpaceRole = when (value) {
            0 -> MEMBER
            1 -> ADMIN
            2 -> OWNER
            else -> UNKNOWN
        }
    }
}
