package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.data.CacheStore
import com.mqttsnet.thinglinks.core.data.LocalCache
import com.mqttsnet.thinglinks.core.data.Page
import com.mqttsnet.thinglinks.core.data.Pager
import com.mqttsnet.thinglinks.core.data.PagerState
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.network.NetworkMonitor
import com.mqttsnet.thinglinks.core.network.recovered
import com.mqttsnet.thinglinks.core.realtime.RealtimeChannel
import com.mqttsnet.thinglinks.core.realtime.RealtimeMessage
import com.mqttsnet.thinglinks.core.realtime.RealtimeSocket
import com.mqttsnet.thinglinks.core.realtime.RealtimeState
import com.mqttsnet.thinglinks.core.realtime.RealtimeTransport
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory
import kotlinx.io.readString
import kotlinx.io.writeString
import kotlinx.serialization.builtins.serializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FoundationTest {
    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) {
            this.session = session
        }
    }

    private class MemoryCache : CacheStore {
        val values = mutableMapOf<String, String>()
        override fun read(key: String) = values[key]
        override fun write(key: String, value: String?) {
            if (value == null) values.remove(key) else values[key] = value
        }
        override fun clear() = values.clear()
    }

    @Test
    fun separatesCacheByTenantAndClearsOnSignOut() = runTest {
        val store = MemoryCache()
        val cache = LocalCache(store, Session("t", "r", "7"))
        cache.write("spaces", String.serializer(), "a")
        cache.onSession(Session("t2", "r2", "8"))
        assertNull(cache.read("spaces", String.serializer()))
        cache.onSession(Session("t3", "r3", "7"))
        assertEquals("a", cache.read("spaces", String.serializer()))
        // 等待时换了企业，不能存到新的企业
        cache.refresh("spaces", String.serializer()) { "b".also { cache.onSession(Session("t4", "r4", "8")) } }
        assertNull(cache.read("spaces", String.serializer()))
        cache.onSession(null)
        assertTrue(store.values.isEmpty())
        // 没有登录时不写
        cache.write("spaces", String.serializer(), "c")
        assertTrue(store.values.isEmpty())
    }

    @Test
    fun dropsUnreadableCache() {
        val store = MemoryCache().apply { values["7/count"] = "旧格式" }
        val cache = LocalCache(store, Session("t", "r", "7"))
        assertNull(cache.read("count", Int.serializer()))
        assertTrue(store.values.isEmpty())
        // 上次退出时没清完的，启动时清掉
        store.values["7/spaces"] = "a"
        LocalCache(store, null)
        assertTrue(store.values.isEmpty())
    }

    @Test
    fun keepsItemsWhenPagingFails() = runTest {
        var broken = false
        val pager = Pager<String>(1, { it }) { page -> if (broken) throw ApiException(ApiErrorKind.OFFLINE, "no") else Page(listOf("$page"), hasMore = true) }
        assertNull(pager.state.value.items)
        pager.refresh()
        broken = true
        pager.loadMore()
        assertEquals(listOf("1"), pager.state.value.items)
        assertEquals("no", pager.state.value.moreError?.message)
        pager.refresh()
        assertEquals(listOf("1") to "no", pager.state.value.items to pager.state.value.error?.message)
        broken = false
        pager.refresh()
        pager.loadMore()
        assertEquals(listOf("1", "2"), pager.state.value.items)
        assertNull(pager.state.value.moreError)
    }

    @Test
    fun remembersItemsGoneWhileRefreshing() = runTest {
        val server = mutableListOf("a", "b", "c", "d")
        lateinit var pager: Pager<String>
        pager = Pager(2, { it }) { page ->
            val from = (page - 1) * 2
            Page(server.drop(from).take(2), hasMore = from + 2 < server.size).also {
                // 第一页还没返回，服务端就少了一项
                if (page == 1 && "a" in server) {
                    server.remove("a")
                    pager.markGone("a")
                }
            }
        }
        pager.refresh()
        pager.loadMore()
        assertEquals(listOf("a", "b", "c"), pager.state.value.items)
    }

    /** 页面关掉后又回来，要能接着加载 */
    @Test
    fun loadsAgainAfterCancelled() = runTest {
        var waits = false
        val pager = Pager<String>(1, { it }) { page ->
            if (waits) awaitCancellation()
            Page(listOf("$page"), hasMore = true)
        }
        pager.refresh()
        waits = true
        for (load in listOf(pager::loadMore, pager::refresh)) {
            val job = launch { load() }
            runCurrent()
            job.cancel()
            job.join()
            assertEquals(PagerState(listOf("1"), hasMore = true), pager.state.value)
        }
        waits = false
        pager.loadMore()
        assertEquals(listOf("1", "2"), pager.state.value.items)
    }

    @Test
    fun recoversOnlyAfterGoingOffline() = runTest {
        val monitor = object : NetworkMonitor {
            override val online = MutableStateFlow(true)
        }
        var recovered = 0
        val job = launch { monitor.recovered().collect { recovered++ } }
        runCurrent()
        assertEquals(0, recovered)
        monitor.online.value = false
        runCurrent()
        monitor.online.value = true
        runCurrent()
        assertEquals(1, recovered)
        job.cancel()
    }

    private fun client(store: SessionStore, engine: MockEngine) = ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, HttpClient(engine) { configure() }))
    private fun temporary(name: String) = Path(SystemTemporaryDirectory, "thinglinks-$name-${kotlin.random.Random.nextLong()}")

    @Test
    fun uploadsAgainWithNewToken() = runTest {
        val file = temporary("upload")
        SystemFileSystem.sink(file).buffered().use { it.writeString("内容") }
        val bodies = mutableListOf<String>()
        val progress = mutableListOf<Long>()
        val files = client(
            MemoryStore(Session("old", "r", "7")),
            MockEngine { request ->
                val json = headersOf(HttpHeaders.ContentType, "application/json")
                when {
                    request.url.encodedPath.endsWith("/refresh") -> respond("""{"code":0,"data":{"token":"new","refreshToken":"r2","tenantId":"7"}}""", headers = json)
                    request.headers["Token"] == "old" -> respond("""{"code":40001}""", HttpStatusCode.Unauthorized, json)
                    else -> {
                        bodies += request.body.toByteArray().decodeToString()
                        respond("""{"code":0,"data":{"id":"1"}}""", headers = json)
                    }
                }
            },
        ).files
        assertEquals("""{"id":"1"}""", files.upload("/upload", file.toString(), "a\"b.txt", "text/plain", mapOf("kind" to "x")) { done, _ -> progress += done })
        val body = bodies.single()
        assertTrue("内容" in body && "kind" in body && "filename=\"a_b.txt\"" in body)
        assertTrue(progress.isNotEmpty())
        SystemFileSystem.delete(file)
    }

    @Test
    fun downloadsOnlyCompleteFiles() = runTest {
        val file = temporary("download")
        var failing = false
        val files = client(
            MemoryStore(Session("t", "r", "7")),
            MockEngine {
                if (failing) {
                    respond("""{"code":-9,"msg":"文件不存在"}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
                } else {
                    respond("0123456789", headers = headersOf(HttpHeaders.ContentType to listOf("application/octet-stream"), HttpHeaders.ContentLength to listOf("10")))
                }
            },
        ).files
        val progress = mutableListOf<Pair<Long, Long?>>()
        files.download("/file", file.toString()) { done, total -> progress += done to total }
        assertEquals("0123456789", SystemFileSystem.source(file).buffered().use { it.readString() })
        assertEquals(10L to 10L, progress.last())
        // 服务端返回错误时，原来的文件还在，也不留下临时文件
        failing = true
        assertEquals("文件不存在", assertFailsWith<ApiException> { files.download("/file", file.toString()) }.message)
        assertEquals("0123456789", SystemFileSystem.source(file).buffered().use { it.readString() })
        assertFalse(SystemFileSystem.exists(Path("$file.part")))
        SystemFileSystem.delete(file)
    }

    private class FakeTransport : RealtimeTransport {
        val events = mutableListOf<String>()
        var failures = 0
        lateinit var incoming: Channel<RealtimeMessage>

        override suspend fun connect(session: Session): RealtimeSocket {
            events += "connect ${session.tenantId}"
            if (failures-- > 0) error("offline")
            incoming = Channel(Channel.UNLIMITED)
            val messages = incoming
            return object : RealtimeSocket {
                override val messages = messages.receiveAsFlow()
                override suspend fun subscribe(topic: String) {
                    events += "+$topic"
                }
                override suspend fun unsubscribe(topic: String) {
                    events += "-$topic"
                }
                override suspend fun close() {
                    events += "close"
                }
            }
        }
    }

    @Test
    fun reconnectsAndRestoresSubscriptions() = runTest {
        val session = MutableStateFlow<Session?>(null)
        val transport = FakeTransport()
        val channel = RealtimeChannel(session, transport)
        val running = launch { channel.run() }
        val received = mutableListOf<String>()
        val first = launch { channel.subscribe("a").toList(received) }
        val second = launch { channel.subscribe("a").collect { } }
        runCurrent()
        // 没有登录时不连接
        assertEquals(RealtimeState.IDLE to emptyList(), channel.state.value to transport.events.toList())

        session.value = Session("t", "r", "7")
        runCurrent()
        transport.incoming.send(RealtimeMessage("a", "1"))
        transport.incoming.send(RealtimeMessage("b", "x"))
        runCurrent()
        assertEquals(listOf("1"), received)

        // 断开后先等一会儿，连不上等得更久，连上后恢复订阅
        transport.failures = 1
        transport.incoming.close()
        runCurrent()
        assertEquals(RealtimeState.WAITING, channel.state.value)
        advanceTimeBy(1_001)
        assertEquals(RealtimeState.WAITING, channel.state.value)
        advanceTimeBy(2_001)
        assertEquals(RealtimeState.CONNECTED, channel.state.value)

        // 同一个主题最后一个离开时才取消订阅；刷新令牌不重连；换企业时断开重连
        first.cancel()
        runCurrent()
        session.value = Session("t2", "r2", "7")
        runCurrent()
        second.cancel()
        runCurrent()
        session.value = Session("t3", "r3", "8")
        runCurrent()
        assertEquals(listOf("connect 7", "+a", "close", "connect 7", "connect 7", "+a", "-a", "close", "connect 8"), transport.events)

        session.value = null
        runCurrent()
        assertEquals(RealtimeState.IDLE to "close", channel.state.value to transport.events.last())
        running.cancel()
    }

    @Test
    fun staysUnsupportedWithoutTransport() = runTest {
        val channel = RealtimeChannel(MutableStateFlow(Session("t", "r", "7")), null)
        val running = launch { channel.run() }
        runCurrent()
        assertEquals(RealtimeState.UNSUPPORTED, channel.state.value)
        running.cancel()
    }
}
