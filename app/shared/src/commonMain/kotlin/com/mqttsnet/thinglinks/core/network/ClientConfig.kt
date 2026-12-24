package com.mqttsnet.thinglinks.core.network

import com.mqttsnet.thinglinks.core.locale.Localization

/**
 * 服务端连接配置。
 *
 * @property baseUrl 网关地址，不带结尾斜杠，例如 `https://example.com/api`
 * @property clientId 客户端标识
 * @property clientSecret 公开客户端的兼容参数，会打进安装包，不能当作机密
 * @property localization 界面的语言和错误提示
 * @property environment 打包时选定的环境，生产环境只允许 HTTPS
 */
public data class ClientConfig(
    val baseUrl: String,
    val clientId: String,
    val clientSecret: String,
    val localization: Localization,
    val environment: AppEnvironment = AppEnvironment.DEV,
) {
    init {
        require(environment != AppEnvironment.PROD || baseUrl.startsWith("https://")) { "生产环境只允许 HTTPS" }
    }
}
