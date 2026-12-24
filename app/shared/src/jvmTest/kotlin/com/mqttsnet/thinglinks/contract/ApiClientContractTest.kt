package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** 与小程序共用 contracts/cases/api-client.json：依次返回 replies，核对实际发出的请求和结果 */
class ApiClientContractTest {
    @Serializable
    private data class Case(
        val name: String,
        val session: Session? = null,
        val request: Request,
        val replies: List<Reply>,
        val sent: List<Sent>,
        val data: JsonElement? = null,
        val error: Failure? = null,
        val sessionAfter: Session? = null,
    )

    @Serializable
    private data class Request(val method: String, val path: String)

    @Serializable
    private data class Reply(val status: Int, val body: JsonElement) {
        /** 用例里把 body 写成字符串，表示返回的不是 JSON */
        val text get() = if (body is JsonPrimitive) body.content else body.toString()
        val type get() = if (body is JsonPrimitive) "text/html" else "application/json"
    }

    @Serializable
    private data class Sent(val path: String, val token: String? = null, val tenantId: String? = null)

    @Serializable
    private data class Failure(val kind: String, val code: Int? = null, val message: String? = null)

    private class MemoryStore(var session: Session?) : SessionStore {
        override fun load() = session
        override fun save(session: Session?) {
            this.session = session
        }
    }

    /** 跑完全部用例再汇总，一次能看到所有不符合的 */
    @Test
    fun apiClient() {
        val failures = contractCases<Case>("api-client.json").mapNotNull { case -> runCatching { verify(case) }.exceptionOrNull()?.message }
        assertEquals(emptyList(), failures)
    }

    private fun verify(case: Case) = runTest {
        val sent = mutableListOf<Sent>()
        val store = MemoryStore(case.session)
        val engine = MockEngine { request ->
            sent += Sent(request.url.encodedPath, request.headers["Token"], request.headers["TenantId"])
            val reply = case.replies[sent.size - 1]
            respond(reply.text, HttpStatusCode.fromValue(reply.status), headersOf(HttpHeaders.ContentType, reply.type))
        }
        val api = ApiClient(ClientConfig("http://test", "id", "secret"), store, HttpClient(engine) { configure() }, retryDelays = emptyList())

        val result = runCatching { api.request(HttpMethod.parse(case.request.method), case.request.path, JsonElement.serializer()) }

        assertEquals(case.sent, sent, case.name)
        assertEquals(case.sessionAfter, store.session, case.name)
        assertEquals(case.sessionAfter, api.session.value, case.name)
        val expected = case.error
        if (expected == null) {
            assertEquals(case.data, result.getOrThrow(), case.name)
        } else {
            val error = assertIs<ApiException>(result.exceptionOrNull(), case.name)
            assertEquals(expected.kind, error.kind.name.lowercase().replace('_', '-'), case.name)
            expected.code?.let { assertEquals(it, error.code, case.name) }
            expected.message?.let { assertEquals(it, error.message, case.name) }
        }
    }
}
