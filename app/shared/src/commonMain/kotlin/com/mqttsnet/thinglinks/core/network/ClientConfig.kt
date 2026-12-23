package com.mqttsnet.thinglinks.core.network

/**
 * 服务端连接配置。
 *
 * @property baseUrl 网关地址，不带结尾斜杠，例如 `https://example.com/api`
 * @property clientId 客户端标识
 * @property clientSecret 公开客户端的兼容参数，会打进安装包，不能当作机密
 */
public data class ClientConfig(
    val baseUrl: String,
    val clientId: String,
    val clientSecret: String,
)
