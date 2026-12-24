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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.builtins.serializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ApiClientTest {
    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) {
            this.session = session
        }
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

    /** 刷新令牌只能用一次，页面关掉时也要等到新的 */
    @Test
    fun leavingPageKeepsRefreshedTokens() = runTest {
        val refreshing = CompletableDeferred<Unit>()
        val api = refreshingClient(refreshing)
        val page = launch { api.text("/a") }
        refreshing.await()
        page.cancel()
        page.join()
        waitUntil { store.session?.token == "new" }
        assertEquals("/b", api.text("/b"))
    }

    @Test
    fun signingOutDuringRefreshStaysSignedOut() = runTest {
        val refreshing = CompletableDeferred<Unit>()
        val api = refreshingClient(refreshing)
        val request = async { runCatching { api.text("/a") }.exceptionOrNull() }
        refreshing.await()
        api.update(null)
        assertEquals(ApiErrorKind.SIGNED_OUT, (request.await() as ApiException).kind)
        assertNull(store.session)
        assertEquals(false, api.sessionExpired)
    }

    private fun refreshingClient(refreshing: CompletableDeferred<Unit>) = client { request ->
        when {
            request.url.encodedPath.endsWith("/refresh") -> {
                refreshing.complete(Unit)
                delay(100)
                reply("""{"code":0,"data":{"token":"new","refreshToken":"refresh-2","tenantId":"7"}}""")
            }
            request.headers["Token"] == "new" -> reply("""{"code":0,"data":"${request.url.encodedPath}"}""")
            else -> reply(expired, HttpStatusCode.Unauthorized)
        }
    }

    private suspend fun waitUntil(condition: () -> Boolean) = withContext(Dispatchers.Default) { withTimeout(2_000) { while (!condition()) delay(10) } }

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
