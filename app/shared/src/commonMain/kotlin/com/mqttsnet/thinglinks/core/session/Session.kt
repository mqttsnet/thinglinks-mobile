package com.mqttsnet.thinglinks.core.session

import kotlinx.serialization.Serializable

/** 登录态。刚注册、还没加入企业的用户没有 [tenantId]。 */
@Serializable
public data class Session(
    val token: String,
    val refreshToken: String,
    val tenantId: String? = null,
) {
    /** 避免令牌随日志输出 */
    override fun toString(): String = "Session(tenantId=$tenantId)"
}
