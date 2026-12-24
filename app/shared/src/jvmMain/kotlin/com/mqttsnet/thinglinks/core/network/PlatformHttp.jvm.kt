package com.mqttsnet.thinglinks.core.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.ConnectionPool

/** 保留着的连接。断网或换网络后，旧连接不会马上报错，继续用要等到超时 */
public object HttpConnections {
    internal val pool = ConnectionPool()

    /** 断网和恢复时调用，之后的请求重新连接。不能在主线程调用 */
    public fun reset(): Unit = pool.evictAll()
}

internal actual fun platformHttpClient(setup: HttpClientConfig<*>.() -> Unit): HttpClient = HttpClient(OkHttp) {
    engine { config { connectionPool(HttpConnections.pool) } }
    setup()
}
