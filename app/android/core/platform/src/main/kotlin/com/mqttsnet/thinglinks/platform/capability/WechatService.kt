package com.mqttsnet.thinglinks.platform.capability

/** 微信登录和分享。接入前要在微信开放平台取得 AppID */
interface WechatService {
    /** 为 false 时页面不显示入口 */
    val available: Boolean

    /** 返回授权码，由服务端用它确认身份 */
    suspend fun authorize(): CapabilityResult<String>
    suspend fun share(content: ShareContent): CapabilityResult<Unit>
}

data class ShareContent(val title: String, val url: String, val summary: String? = null)
