package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class FlowTest {
    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) { this.session = session }
    }

    private val store = MemoryStore(Session("t", "r"))

    @Test
    fun signsOutWhileOffline() = runTest {
        thinglinks { error("offline") }.auth.signOut()
        assertNull(store.session)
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

    private fun thinglinks(data: (String) -> String): ThingLinks {
        val http = HttpClient(MockEngine { respond("""{"code":0,"data":${data(it.url.encodedPath)}}""") }) { configure() }
        return ThingLinks(ApiClient(ClientConfig("http://test", "id", "secret"), store, http))
    }
}
