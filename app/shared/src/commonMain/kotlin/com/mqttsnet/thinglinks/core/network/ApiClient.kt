package com.mqttsnet.thinglinks.core.network

import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlin.io.encoding.Base64
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/** 统一处理请求头、错误和令牌刷新，规则由 contracts/cases/api-client.json 约束。业务代码不直接使用 HttpClient。 */
internal class ApiClient(
    private val config: ClientConfig,
    private val store: SessionStore,
    private val http: HttpClient = HttpClient { configure() },
) {
    private val refreshLock = Mutex()
    private val current = MutableStateFlow(store.load())
    val session: StateFlow<Session?> = current.asStateFlow()

    /** 网关返回没有资源权限时发出。短时间内多次只保留一次 */
    private val denied = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val forbidden: SharedFlow<Unit> = denied.asSharedFlow()

    /** 上一次退出是因为登录失效，而不是用户自己退出 */
    var sessionExpired: Boolean = false
        private set

    /** 换企业时，在新的登录态发出之前调用 */
    var onTenantChange: () -> Unit = {}

    fun update(session: Session?) = update(session, expired = false)

    private fun update(session: Session?, expired: Boolean) {
        store.save(session)
        // 先改原因再通知，登录页出现时就能读到
        sessionExpired = expired
        if (session?.tenantId != current.value?.tenantId) onTenantChange()
        current.value = session
    }

    private fun expire(): ApiException {
        update(null, expired = true)
        return signedOut()
    }

    suspend fun <T> request(
        method: HttpMethod,
        path: String,
        result: DeserializationStrategy<T>,
        query: Map<String, String?> = emptyMap(),
        body: JsonElement? = null,
    ): T = logged(method, path) { decode(result, reply(method, path, query, body).requireData()) }

    /** 只关心成功与否，不看返回内容 */
    suspend fun execute(method: HttpMethod, path: String, query: Map<String, String?> = emptyMap(), body: JsonElement? = null) {
        logged(method, path) { reply(method, path, query, body).requireData() }
    }

    /** 失败时记一条。参数和返回内容可能有个人信息，不记 */
    private suspend fun <T> logged(method: HttpMethod, path: String, block: suspend () -> T): T = try {
        block()
    } catch (error: ApiException) {
        Log.warn("network", "${method.value} $path ${error.kind}" + error.code?.let { " $it" }.orEmpty())
        throw error
    }

    private suspend fun reply(method: HttpMethod, path: String, query: Map<String, String?>, body: JsonElement?): Reply {
        val used = current.value?.token
        var reply = send(method, path, query, body)
        if (reply.expired && used != null) {
            renew(used)
            reply = send(method, path, query, body)
            // 刚换的令牌也不被接受，再试没有意义
            if (reply.expired) throw expire()
        }
        // 只要求登录的接口（/anyone/）与资源无关，重新获取也没有用
        if (reply.forbidden && "/anyone/" !in path) denied.tryEmit(Unit)
        return reply
    }

    /** 刷新令牌只能用一次，所以同时过期的请求只能有一个去刷新，其余等它的结果。 */
    private suspend fun renew(used: String) = refreshLock.withLock {
        val latest = current.value ?: throw signedOut()
        if (latest.token != used) return@withLock
        val reply = send(HttpMethod.Post, "/oauth/anyTenant/refresh", emptyMap(), buildJsonObject { put("refreshToken", latest.refreshToken) })
        // 服务端只用 401 表示拒绝刷新。断网、网关出错、系统繁忙都不是拒绝，保留登录态，把错误抛给调用方
        if (reply.unauthorized) throw expire()
        update(decode(Session.serializer(), reply.requireData()))
    }

    private suspend fun send(method: HttpMethod, path: String, query: Map<String, String?>, body: JsonElement?): Reply {
        val (status, text) = try {
            val response = http.request(config.baseUrl + path) {
                this.method = method
                query.forEach { (name, value) -> if (value != null) parameter(name, value) }
                header("Authorization", Base64.encode("${config.clientId}:${config.clientSecret}".encodeToByteArray()))
                current.value?.takeUnless { path.beforeSignIn }?.let { session ->
                    header("Token", session.token)
                    session.tenantId?.let { header("TenantId", it) }
                }
                if (body != null) {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
            response.status to response.bodyAsText()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw ApiException(ApiErrorKind.OFFLINE, "网络连接失败，请稍后重试", cause = error)
        }
        val envelope = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: throw unavailable()
        val code = (envelope["code"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull ?: throw unavailable()
        return Reply(status, path.beforeSignIn, code, envelope["data"], (envelope["msg"] as? JsonPrimitive)?.contentOrNull)
    }

    /** 401 和 403 由网关表示登录状态；登录前的接口没有登录状态，只看 [code] */
    private class Reply(private val status: HttpStatusCode, private val beforeSignIn: Boolean, val code: Int, val data: JsonElement?, val message: String?) {
        val unauthorized get() = status == HttpStatusCode.Unauthorized
        val expired get() = unauthorized && !beforeSignIn
        val forbidden get() = status == HttpStatusCode.Forbidden && !beforeSignIn

        fun requireData(): JsonElement = when {
            expired -> throw signedOut()
            forbidden -> throw ApiException(ApiErrorKind.FORBIDDEN, message ?: "没有权限", code)
            code != 0 -> throw ApiException(ApiErrorKind.BUSINESS, message ?: "操作失败", code)
            else -> data ?: JsonNull
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** 登录前的接口不带登录态，返回的错误都是业务错误，不代表登录失效 */
        private val String.beforeSignIn get() = "/anyTenant/" in this

        fun HttpClientConfig<*>.configure() {
            install(ContentNegotiation) { json(json) }
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 30_000
            }
        }

        private fun <T> decode(type: DeserializationStrategy<T>, data: JsonElement): T = try {
            json.decodeFromJsonElement(type, data)
        } catch (error: SerializationException) {
            throw unavailable(error)
        }

        private fun unavailable(cause: Throwable? = null) = ApiException(ApiErrorKind.UNAVAILABLE, "服务暂时不可用，请稍后重试", cause = cause)

        private fun signedOut() = ApiException(ApiErrorKind.SIGNED_OUT, "登录已失效，请重新登录")
    }
}
