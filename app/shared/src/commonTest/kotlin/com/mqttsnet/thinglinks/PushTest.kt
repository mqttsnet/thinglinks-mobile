package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.push.PushBackend
import com.mqttsnet.thinglinks.feature.push.PushBinding
import com.mqttsnet.thinglinks.feature.push.PushListener
import com.mqttsnet.thinglinks.feature.push.PushProvider
import com.mqttsnet.thinglinks.feature.push.PushServices
import com.mqttsnet.thinglinks.feature.push.PushState
import com.mqttsnet.thinglinks.feature.push.PushStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PushTest {
    private val events = mutableListOf<String>()
    private var online = true
    private var broken = false

    private val sessions = object : SessionStore {
        var session: Session? = Session("t", "r", "7")
        override fun load() = session
        override fun save(session: Session?) {
            this.session = session
            if (session == null) events += "清登录态"
        }
    }

    private val provider = object : PushProvider {
        lateinit var listener: PushListener
        override val channel = "fake"
        override fun start(listener: PushListener) {
            this.listener = listener
        }
        override fun stop() {
            events += "注销本机"
            if (broken) error("broken")
        }
        override fun remove(notificationId: String) = Unit
        override fun clear() = Unit
    }

    private val backend = object : PushBackend {
        var logins = 0
        override suspend fun bind(installationId: String, channel: String, token: String): PushBinding {
            events += "登记 $token"
            return PushBinding("b-${++logins}", "c-$logins")
        }
        override suspend fun unbind(installationId: String, credential: String) {
            if (!online) throw ApiException(ApiErrorKind.OFFLINE, "offline")
            events += "解绑 $credential"
        }
    }

    private val store = object : PushStore {
        val values = mutableMapOf<String, String>()
        override fun load(name: String) = values[name]
        override fun save(name: String, value: String?) {
            if (broken) error("broken")
            if (value == null) values.remove(name) else values[name] = value
            if (name == "pending-unbind" && value != null) events += "记下凭证"
        }
    }

    private fun client(push: PushServices?) = ThingLinks(
        ApiClient(
            ClientConfig("http://test", "id", "secret"),
            sessions,
            HttpClient(
                MockEngine {
                    if (!online) throw IllegalStateException("offline")
                    events += "通知平台"
                    respond("""{"code":0,"data":true}""")
                },
            ) { configure() },
        ),
        PlatformServices(push = push),
    )

    /** 用真实时间：虚拟时间会立刻跳过退出登录的等待上限，请求还没发出就结束了 */
    private suspend fun signOut(client: ThingLinks) = withContext(Dispatchers.Default) { client.auth.signOut() }

    private fun TestScope.registered(): ThingLinks {
        val client = client(PushServices(provider, backend, store))
        backgroundScope.launch { client.push.run() }
        runCurrent()
        provider.listener.onToken("a")
        runCurrent()
        assertEquals(PushState.REGISTERED, client.push.state.value)
        return client
    }

    @Test
    fun registersOnlyWhenTokenChanges() = runTest {
        val client = registered()
        provider.listener.onToken("a")
        runCurrent()
        provider.listener.onToken("b")
        runCurrent()
        assertEquals(listOf("登记 a", "登记 b"), events)
        assertTrue(client.push.isCurrent("b-2"))
        assertFalse(client.push.isCurrent("b-1"))
        provider.listener.onFailed("no")
        runCurrent()
        assertEquals(PushState.FAILED, client.push.state.value)
    }

    @Test
    fun signsOutInOrder() = runTest {
        val client = registered()
        events.clear()
        signOut(client)
        assertEquals(listOf("记下凭证", "通知平台", "注销本机", "清登录态"), events)
        // 平台退出时已经一起解绑，不用再补
        assertNull(store.values["pending-unbind"])
        client.push.retryUnbind()
        assertEquals("清登录态", events.last())
        assertFalse(client.push.isCurrent("b-1"))
    }

    @Test
    fun unbindsLaterAfterSigningOutOffline() = runTest {
        val client = registered()
        online = false
        signOut(client)
        assertNull(sessions.session)
        client.push.retryUnbind()
        assertEquals("c-1", store.values["pending-unbind"])
        // 联网后补一次，只补一次
        online = true
        client.push.retryUnbind()
        client.push.retryUnbind()
        assertEquals(1, events.count { it == "解绑 c-1" })
    }

    @Test
    fun neverBlocksSignOut() = runTest {
        val client = registered()
        broken = true
        online = false
        signOut(client)
        assertNull(sessions.session)
    }

    @Test
    fun registersAgainAfterSignInExpired() = runTest {
        val client = registered()
        events.clear()
        // 登录过期后重新登录，标识没变也要换新的绑定号
        backgroundScope.launch { client.push.run() }
        runCurrent()
        provider.listener.onToken("a")
        runCurrent()
        assertEquals(listOf("登记 a"), events)
    }

    @Test
    fun doesNothingWhenNotBuilt() = runTest {
        val client = client(null)
        client.push.run()
        client.push.retryUnbind()
        assertEquals(PushState.NOT_BUILT, client.push.state.value)
        signOut(client)
        assertEquals(listOf("通知平台", "清登录态"), events)
    }
}
