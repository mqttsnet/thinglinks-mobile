package com.mqttsnet.thinglinks.feature.auth

import com.mqttsnet.thinglinks.core.network.ApiException

/** 登录接口特有的失败原因，见 docs/app-login-api.md */
public enum class AuthError {
    /** 验证码错误：留在本页重新输入 */
    WRONG_CODE,

    /** 微信登录没有启用：隐藏按钮 */
    NOT_ENABLED,

    /** 绑定手机号的票据过期：重新授权 */
    TICKET_EXPIRED,
}

/** 不是登录特有的失败时为 null，按普通错误处理 */
public val ApiException.authError: AuthError?
    get() = when (code) {
        -9, -12 -> AuthError.WRONG_CODE
        100200004 -> AuthError.NOT_ENABLED
        100200006 -> AuthError.TICKET_EXPIRED
        else -> null
    }
