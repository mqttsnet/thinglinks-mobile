package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.network.ApiException

/** 空间接口特有的失败原因。和网关的“没有资源权限”不同，不需要重新获取权限。 */
public enum class SpaceError {
    /** 空间不存在，或者我已经不是成员：回到空间列表并刷新 */
    GONE,

    /** 空间身份不够，通常是刚被调整了角色：提示后刷新空间详情 */
    ROLE,
}

/** 不是空间特有的失败时为 null，按普通错误处理 */
public val ApiException.spaceError: SpaceError?
    get() = when (code) {
        100300001 -> SpaceError.GONE
        100300002 -> SpaceError.ROLE
        else -> null
    }
