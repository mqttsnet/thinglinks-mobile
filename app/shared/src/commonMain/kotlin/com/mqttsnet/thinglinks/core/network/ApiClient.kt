package com.mqttsnet.thinglinks.core.network

import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.prepareRequest
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.io.Sink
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
import kotlin.io.encoding.Base64
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** 统一处理请求头、错误和令牌刷新，规则由 contracts/cases/api-client.json 约束。业务代码不直接使用 HttpClient。 */
internal class ApiClient(
    private val config: ClientConfig,
    private val store: SessionStore,
    private val http: HttpClient = platformHttpClient { configure() },
    private val retryDelays: List<Duration> = RETRY_DELAYS,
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

    private val listeners = mutableListOf<(before: Session?, after: Session?, expired: Boolean) -> Unit>()

    /** 在新的登录态发出之前同步调用，界面看到新登录态时，跟着变的内容都已经更新 */
    fun onSessionChange(listener: (before: Session?, after: Session?, expired: Boolean) -> Unit) {
        listeners += listener
    }

    fun update(session: Session?) = update(session, expired = false)

    /** 换成 [fetch] 取得的新令牌，例如切换企业 */
    suspend fun replaceSession(fetch: suspend () -> Session) = detached {
        val session = fetch()
        // 等待时已经退出的，不能又变成已登录
        if (current.value == null) throw signedOut()
        update(session)
    }

    /** 服务端发出新令牌后，旧的就作废。中途取消会丢掉新的，用户要重新登录，所以不跟着页面一起取消 */
    private suspend fun detached(block: suspend () -> Unit) = CoroutineScope(currentCoroutineContext().minusKey(Job)).async { block() }.await()

    private fun update(session: Session?, expired: Boolean) {
        store.save(session)
        // 先改原因再通知，登录页出现时就能读到
        sessionExpired = expired
        val before = current.value
        listeners.forEach { it(before, session, expired) }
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
        retries: Boolean = method == HttpMethod.Get,
    ): T = logged(method, path) { decode(result, reply(method, path, query, body, retries).requireData()) }

    /**
     * 只关心成功与否，不看返回内容
     *
     * @param retries 失败时能不能自动再试。用 GET 发送、但会产生效果的要写 false，例如发验证码；用 POST 发送的查询写 true
     */
    suspend fun execute(method: HttpMethod, path: String, query: Map<String, String?> = emptyMap(), body: JsonElement? = null, retries: Boolean = method == HttpMethod.Get) {
        logged(method, path) { reply(method, path, query, body, retries).requireData() }
    }

    /** 失败时记一条。参数和返回内容可能有个人信息，不记 */
    private suspend fun <T> logged(method: HttpMethod, path: String, block: suspend () -> T): T = try {
        block()
    } catch (error: ApiException) {
        Log.warn("network", "${method.value} $path ${error.kind}" + error.code?.let { " $it" }.orEmpty())
        throw error
    }

    suspend fun upload(path: String, file: UploadFile, fields: Map<String, String>, progress: TransferProgress?): JsonElement = logged(HttpMethod.Post, path) {
        val reply = authorized(path) {
            send(HttpMethod.Post, path) {
                unlimited()
                setBody(multipart(file, fields))
                if (progress != null) onUpload { done, total -> progress.update(done, total) }
            }
        }
        reply.requireData()
    }

    suspend fun download(method: HttpMethod, path: String, query: Map<String, String?>, sink: Sink, progress: TransferProgress?): Unit = logged(method, path) {
        val reply = authorized(path) {
            exchange(method, path, query, { unlimited() }) { response ->
                if (response.isFile) {
                    response.copyTo(sink, progress)
                    null
                } else {
                    parse(path, response.status, response.bodyAsText())
                }
            }
        }
        if (reply != null) {
            reply.requireData()
            throw unavailable()
        }
    }

    private suspend fun reply(method: HttpMethod, path: String, query: Map<String, String?>, body: JsonElement?, retries: Boolean): Reply = authorized(path) {
        retrying(if (retries) retryDelays else emptyList()) {
            send(method, path, query) {
                if (body != null) {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
        }
    }

    /** 查询遇到临时故障时自动再试。写操作可能已经生效，不能再发一次；等了很久才超时的也不再试 */
    private suspend fun retrying(delays: List<Duration>, send: suspend () -> Reply): Reply {
        for (wait in delays) {
            try {
                return send()
            } catch (error: ApiException) {
                if (error.cause.isTimeout) throw error
                delay(wait)
            }
        }
        return send()
    }

    /** 令牌过期时刷新后再发一次 */
    private suspend fun <T : Reply?> authorized(path: String, send: suspend () -> T): T {
        val used = current.value?.token
        var reply = send()
        if (reply?.expired == true && used != null) {
            renew(used)
            reply = send()
            // 刚换的令牌也不被接受，再试没有意义
            if (reply?.expired == true) throw expire()
        }
        // 只要求登录的接口（/anyone/）与资源无关，重新获取也没有用
        if (reply?.forbidden == true && "/anyone/" !in path) denied.tryEmit(Unit)
        return reply
    }

    /** 刷新令牌只能用一次，所以同时过期的请求只能有一个去刷新，其余等它的结果。 */
    private suspend fun renew(used: String) = detached { refreshLock.withLock { refresh(used) } }

    private suspend fun refresh(used: String) {
        val latest = current.value ?: throw signedOut()
        if (latest.token != used) return
        val reply = send(HttpMethod.Post, "/oauth/anyTenant/refresh") {
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("refreshToken", latest.refreshToken) })
        }
        // 等待时已经退出的，不能又变成已登录
        if (current.value?.token != used) throw signedOut()
        // 服务端只用 401 表示拒绝刷新。断网、网关出错、系统繁忙都不是拒绝，保留登录态，把错误抛给调用方
        if (reply.unauthorized) throw expire()
        update(decode(Session.serializer(), reply.requireData()))
    }

    private suspend fun send(method: HttpMethod, path: String, query: Map<String, String?> = emptyMap(), content: HttpRequestBuilder.() -> Unit): Reply =
        exchange(method, path, query, content) { parse(path, it.status, it.bodyAsText()) }

    private suspend fun <T> exchange(
        method: HttpMethod,
        path: String,
        query: Map<String, String?>,
        content: HttpRequestBuilder.() -> Unit,
        read: suspend (HttpResponse) -> T,
    ): T = try {
        http.prepareRequest(config.baseUrl + path) {
            this.method = method
            query.forEach { (name, value) -> if (value != null) parameter(name, value) }
            header("Locale", config.localization.language.code)
            header("Authorization", Base64.encode("${config.clientId}:${config.clientSecret}".encodeToByteArray()))
            current.value?.takeUnless { path.beforeSignIn }?.let { session ->
                header("Token", session.token)
                session.tenantId?.let { header("TenantId", it) }
            }
            content()
        }.execute { read(it) }
    } catch (error: CancellationException) {
        throw error
    } catch (error: ApiException) {
        throw error
    } catch (error: Exception) {
        throw failure(ApiErrorKind.OFFLINE, cause = error)
    }

    private fun parse(path: String, status: HttpStatusCode, text: String): Reply {
        val envelope = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: throw unavailable()
        val code = (envelope["code"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull ?: throw unavailable()
        return Reply(status, path.beforeSignIn, code, envelope["data"], (envelope["msg"] as? JsonPrimitive)?.contentOrNull)
    }

    /** 401 和 403 由网关表示登录状态；登录前的接口没有登录状态，只看 [code] */
    private inner class Reply(private val status: HttpStatusCode, private val beforeSignIn: Boolean, val code: Int, val data: JsonElement?, val message: String?) {
        val unauthorized get() = status == HttpStatusCode.Unauthorized
        val expired get() = unauthorized && !beforeSignIn
        val forbidden get() = status == HttpStatusCode.Forbidden && !beforeSignIn

        fun requireData(): JsonElement = when {
            expired -> throw signedOut()
            forbidden -> throw failure(ApiErrorKind.FORBIDDEN, message, code)
            code != 0 -> throw failure(ApiErrorKind.BUSINESS, message, code)
            else -> data ?: JsonNull
        }
    }

    private fun <T> decode(type: DeserializationStrategy<T>, data: JsonElement): T = try {
        json.decodeFromJsonElement(type, data)
    } catch (error: SerializationException) {
        throw unavailable(error)
    }

    /** 服务端给了原因就用服务端的 */
    private fun failure(kind: ApiErrorKind, message: String? = null, code: Int? = null, cause: Throwable? = null) =
        ApiException(kind, message ?: config.localization.message(kind), code, cause = cause)

    private fun unavailable(cause: Throwable? = null) = failure(ApiErrorKind.UNAVAILABLE, cause = cause)

    private fun signedOut() = failure(ApiErrorKind.SIGNED_OUT)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private val RETRY_DELAYS = listOf(300.milliseconds, 1.seconds)

        /** 登录前的接口不带登录态，返回的错误都是业务错误，不代表登录失效 */
        private val String.beforeSignIn get() = "/anyTenant/" in this

        fun HttpClientConfig<*>.configure() {
            install(ContentNegotiation) { json(json) }
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 30_000
            }
        }
    }
}
