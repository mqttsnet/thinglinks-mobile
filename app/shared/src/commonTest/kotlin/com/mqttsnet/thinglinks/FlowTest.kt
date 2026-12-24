package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.open.NotificationCheck
import com.mqttsnet.thinglinks.feature.open.NotificationTarget
import com.mqttsnet.thinglinks.feature.open.NotificationType
import com.mqttsnet.thinglinks.feature.open.OpenStep
import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.generated.AppResource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FlowTest {
    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) {
            this.session = session
        }
    }

    private val store = MemoryStore(Session("t", "r"))

    @Test
    fun signsOutWhileOffline() = runTest {
        thinglinks { error("offline") }.auth.signOut()
        assertNull(store.session)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun signsOutWithoutWaitingForServer() = runTest {
        val http = HttpClient(
            MockEngine {
                delay(30_000)
                respond("{}")
            },
        ) { configure() }
        ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http)).auth.signOut()
        assertNull(store.session)
        assertTrue(testScheduler.currentTime < 5_000)
    }

    @Test
    fun entersTenantAfterJoining() = runTest {
        val paths = mutableListOf<String>()
        thinglinks { path ->
            paths += path
            if (path.endsWith("/switchTenantAndOrg")) """{"token":"new","refreshToken":"r2","tenantId":"8"}""" else "true"
        }.tenants.join("8")
        assertEquals(listOf("/base/anyone/joinTenant", "/oauth/anyone/switchTenantAndOrg"), paths)
        assertEquals("8", store.session?.tenantId)
    }

    @Test
    fun remembersWhySessionEnded() = runTest {
        val http = HttpClient(MockEngine { respond("""{"code":40001,"msg":"expired"}""", HttpStatusCode.Unauthorized) }) { configure() }
        val thinglinks = ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http))
        assertFailsWith<ApiException> { thinglinks.users.me() }
        assertNull(store.session)
        assertTrue(thinglinks.sessionExpired)
        // 自己退出时不提示登录失效
        thinglinks.auth.signOut()
        assertFalse(thinglinks.sessionExpired)
    }

    @Test
    fun reloadsAccessWhenForbidden() = runTest {
        store.session = Session("t", "r", "7")
        var resources = listOf("mobile:space", "mobile:space:add")
        val http = HttpClient(
            MockEngine { request ->
                if (request.url.encodedPath.endsWith("/bootstrap")) {
                    respond("""{"code":0,"data":{"resources":[${resources.joinToString { "\"$it\"" }}]}}""")
                } else {
                    respond("""{"code":403,"msg":"no"}""", HttpStatusCode.Forbidden)
                }
            },
        ) { configure() }
        val thinglinks = ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http))
        suspend fun ready(condition: (Access) -> Boolean) = thinglinks.access.state.first { it is AccessState.Ready && condition(it.access) }

        val updating = launch { thinglinks.access.keepUpdated() }
        ready { it.has(AppResource.SPACE_ADD) }
        // 管理员收回“创建空间”，下一次被拒绝后界面自动更新
        resources = listOf("mobile:space")
        assertFailsWith<ApiException> { thinglinks.spaces.create("示范园") }
        ready { !it.has(AppResource.SPACE_ADD) }
        updating.cancel()
    }

    @Test
    fun clearsAccessWhenSwitchingTenant() = runTest {
        store.session = Session("t", "r", "7")
        val thinglinks = thinglinks { if (it.endsWith("/switchTenantAndOrg")) SWITCHED else """{"resources":["mobile:home"]}""" }
        thinglinks.access.load()
        assertTrue(thinglinks.access.state.value is AccessState.Ready)
        // 新企业的页面一出现，就不能看到上一家企业的权限
        thinglinks.tenants.enter("8")
        assertEquals(AccessState.Loading, thinglinks.access.state.value)
    }

    @Test
    fun ignoresAccessLoadedForPreviousTenant() = runTest {
        store.session = Session("t", "r", "7")
        val requested = CompletableDeferred<Unit>()
        val answer = CompletableDeferred<Unit>()
        val http = HttpClient(
            MockEngine { request ->
                if (request.url.encodedPath.endsWith("/bootstrap")) {
                    requested.complete(Unit)
                    answer.await()
                    respond("""{"code":0,"data":{"resources":["mobile:home"]}}""")
                } else {
                    respond("""{"code":0,"data":$SWITCHED}""")
                }
            },
        ) { configure() }
        val thinglinks = ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http))
        val loading = launch { thinglinks.access.load() }
        requested.await()
        thinglinks.tenants.enter("8")
        answer.complete(Unit)
        loading.join()
        assertEquals(AccessState.Loading, thinglinks.access.state.value)
    }

    @Test
    fun opensInvitationAfterSwitchingTenant() = runTest {
        store.session = Session("t", "r", "7")
        val thinglinks = thinglinks { if (it.endsWith("/switchTenantAndOrg")) SWITCHED else """{"resources":["mobile:home"]}""" }
        fun step() = thinglinks.pending.current.value?.step
        thinglinks.access.load()
        thinglinks.pending.offer(OpenTarget.parse("""{"scene":"spaceInvitation","tenantId":"8","token":"t-1"}""")!!)
        assertEquals(OpenStep.ENTER_TENANT, step())
        thinglinks.tenants.enter("8")
        assertEquals(OpenStep.WAIT_ACCESS, step())
        thinglinks.access.load()
        assertEquals("8", thinglinks.pending.take()?.tenantId)
        assertNull(step())
        // 没有接入确认接口时，不能当成本人的通知
        assertEquals(NotificationCheck.UNSUPPORTED, thinglinks.checkNotification(NotificationTarget("1", "7", "", NotificationType.ALARM)))
    }

    /** 每条短信都要花钱，断网时也不能自动再发 */
    @Test
    fun neverSendsCodeTwice() = runTest {
        var requests = 0
        val http = HttpClient(
            MockEngine {
                requests++
                error("offline")
            },
        ) { configure() }
        assertFailsWith<ApiException> { ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http)).auth.sendCode("13800000000") }
        assertEquals(1, requests)
    }

    private fun thinglinks(data: (String) -> String): ThingLinks {
        val http = HttpClient(MockEngine { respond("""{"code":0,"data":${data(it.url.encodedPath)}}""") }) { configure() }
        return ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http))
    }

    private companion object {
        const val SWITCHED = """{"token":"new","refreshToken":"r2","tenantId":"8"}"""
    }
}
