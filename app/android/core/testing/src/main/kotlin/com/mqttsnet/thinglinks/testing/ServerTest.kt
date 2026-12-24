package com.mqttsnet.thinglinks.testing

import com.mqttsnet.thinglinks.PlatformServices
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.locale.AppLanguage
import com.mqttsnet.thinglinks.core.locale.Localization
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.open.NotificationConfirmer
import com.mqttsnet.thinglinks.feature.push.PushServices
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.assertIs
import kotlin.test.fail

/** 用本机随机端口上的假服务端，把 ViewModel 和共享逻辑真正跑一遍 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class ServerTest {
    private class MemorySession(private var value: Session?) : SessionStore {
        override fun load() = value

        override fun save(session: Session?) {
            value = session
        }
    }

    /** 提示只写错误类型，方便看出是哪一种 */
    private object KindNames : Localization {
        override val language = AppLanguage.CHINESE

        override fun message(kind: ApiErrorKind) = kind.name
    }

    private val main = Executors.newSingleThreadExecutor().asCoroutineDispatcher()

    /** 收到的请求，例如 `POST /mobile/space {"spaceName":"示范园"}` */
    protected val calls = CopyOnWriteArrayList<String>()

    /** 键是 `GET /mobile/space`，没有写的返回 `true` */
    protected val replies = ConcurrentHashMap<String, Pair<Int, String>>()

    /** 返回内容和参数有关时用，优先于 [replies] */
    protected val handlers = ConcurrentHashMap<String, (query: String, body: String) -> Pair<Int, String>>()

    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        executor = Executors.newCachedThreadPool()
        createContext("/") { exchange ->
            val key = "${exchange.requestMethod} ${exchange.requestURI.path}"
            val query = exchange.requestURI.query.orEmpty()
            val sent = exchange.requestBody.readBytes().decodeToString()
            calls += key + (if (query.isEmpty()) "" else "?$query") + " " + sent
            val (status, body) = handlers[key]?.invoke(query, sent) ?: replies[key] ?: ok("true")
            Thread.sleep(30)
            val bytes = body.toByteArray()
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        start()
    }

    protected fun ok(data: String) = 200 to """{"code":0,"data":$data}"""

    protected fun failure(code: Int, message: String) = 200 to """{"code":$code,"msg":"$message"}"""

    protected fun client(
        session: Session? = Session("t", "r", "1"),
        port: Int = server.address.port,
        notifications: NotificationConfirmer? = null,
        push: PushServices? = null,
    ) = ThingLinks(ClientConfig("http://127.0.0.1:$port", "id", "secret", KindNames), MemorySession(session), PlatformServices(notifications = notifications, push = push))

    /** 当前企业里有哪些资源权限 */
    protected fun resources(vararg codes: String) {
        replies["GET /mobile/anyone/bootstrap"] = ok("""{"resources":[${codes.joinToString { "\"$it\"" }}]}""")
    }

    @BeforeTest
    fun startMain() = Dispatchers.setMain(main)

    @AfterTest
    fun stopServer() {
        server.stop(0)
        Dispatchers.resetMain()
        main.close()
    }

    /** 和界面一样在一个线程上跑。真的发请求，所以不能用虚拟时间 */
    protected fun test(block: suspend CoroutineScope.() -> Unit) = runBlocking { withContext(Dispatchers.Main) { withTimeout(10_000) { block() } } }

    protected suspend fun Submission.idle() {
        pending.first { it == null }
    }

    protected suspend fun <T> Loader<T>.settled() = state.first { it !is LoadState.Loading }

    protected suspend fun <T> Loader<T>.value() = assertIs<LoadState.Loaded<T>>(settled()).value

    protected suspend fun until(what: String, check: () -> Boolean) = withTimeoutOrNull(3_000) { while (!check()) delay(5) } ?: fail("等不到：$what")

    protected fun count(call: String) = calls.count { it.startsWith(call) }
}
