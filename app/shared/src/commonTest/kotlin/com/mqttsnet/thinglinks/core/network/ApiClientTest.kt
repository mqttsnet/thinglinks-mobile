package com.mqttsnet.thinglinks.core.network

import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.serializer

class ApiClientTest {
    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) { this.session = session }
    }

    private val expired = """{"code":11013,"msg":"expired"}"""
    private val store = MemoryStore(Session("old", "refresh-1", "7"))

    private fun MockRequestHandleScope.reply(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        ApiClient(ClientConfig("http://test", "id", "secret"), store, HttpClient(MockEngine(handler)) { configure() }, retryDelays = emptyList())

    private suspend fun ApiClient.text(path: String) = request(HttpMethod.Get, path, String.serializer())

    @Test
    fun concurrentExpiryRefreshesOnce() = runTest {
        var refreshes = 0
        val api = client { request ->
            delay(5)
            when {
                request.url.encodedPath.endsWith("/refresh") -> {
                    refreshes++
                    assertNull(request.headers["Token"])
                    reply("""{"code":0,"data":{"token":"new","refreshToken":"refresh-2","tenantId":"7","expire":1}}""")
                }
                request.headers["Token"] == "new" -> reply("""{"code":0,"data":"${request.url.encodedPath}"}""")
                else -> reply(expired, HttpStatusCode.Unauthorized)
            }
        }
        assertEquals(listOf("/a", "/b", "/c"), listOf("/a", "/b", "/c").map { async { api.text(it) } }.awaitAll())
        assertEquals(1, refreshes)
        assertEquals("refresh-2", store.session?.refreshToken)
    }

    @Test
    fun networkErrorDuringRefreshKeepsSession() = runTest {
        val api = client { request ->
            if (request.url.encodedPath.endsWith("/refresh")) error("offline") else reply(expired, HttpStatusCode.Unauthorized)
        }
        assertEquals(ApiErrorKind.OFFLINE, assertFailsWith<ApiException> { api.text("/a") }.kind)
        assertNotNull(store.session)
    }

    @Test
    fun sessionNeverPrintsTokens() {
        assertEquals("Session(tenantId=7)", Session("secret-token", "secret-refresh", "7").toString())
    }
}
