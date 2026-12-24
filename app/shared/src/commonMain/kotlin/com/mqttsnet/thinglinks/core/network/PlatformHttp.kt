package com.mqttsnet.thinglinks.core.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/** 各平台用哪个引擎发请求 */
internal expect fun platformHttpClient(setup: HttpClientConfig<*>.() -> Unit): HttpClient
