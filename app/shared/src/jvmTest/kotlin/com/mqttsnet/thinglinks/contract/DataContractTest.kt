package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.core.data.Page
import com.mqttsnet.thinglinks.core.data.Pager
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.realtime.reconnectDelay
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.version.SkippedVersionStore
import com.mqttsnet.thinglinks.feature.version.UpdateAdvice
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import com.mqttsnet.thinglinks.feature.version.VersionPolicy
import com.mqttsnet.thinglinks.feature.version.VersionSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** 请求重试、分页、版本检查和重连的规则，小程序跑同一份用例 */
class DataContractTest {
    private object NoSession : SessionStore {
        override fun load(): Session? = null
        override fun save(session: Session?) = Unit
    }

    @Serializable
    private data class RetryCase(val name: String, val method: String, val retries: Boolean? = null, val replies: List<String>, val attempts: Int, val error: String?)

    @Test
    fun retries() = contractCases<RetryCase>("request-retry.json").forEach { case ->
        runTest {
            var attempts = 0
            val http = HttpClient(
                MockEngine {
                    when (case.replies[attempts++]) {
                        "offline" -> throw IOException("offline")
                        "timeout" -> throw HttpRequestTimeoutException("http://test", 30_000)
                        "unavailable" -> respond("<html>")
                        "business" -> respond("""{"code":-9,"msg":"no"}""")
                        else -> respond("""{"code":0,"data":true}""")
                    }
                },
            ) { configure() }
            val api = ApiClient(ClientConfig("http://test", "id", "secret"), NoSession, http, List(2) { Duration.ZERO })
            val error = runCatching { api.execute(HttpMethod.parse(case.method), "/a", retries = case.retries ?: (case.method == "GET")) }.exceptionOrNull() as ApiException?
            assertEquals(case.error, error?.kind?.name?.lowercase(), case.name)
            assertEquals(case.attempts, attempts, case.name)
        }
    }

    @Serializable
    private data class PagingCase(
        val name: String,
        val pageSize: Int,
        val server: List<String>,
        val actions: List<List<String>>,
        val items: List<String>,
        val requested: List<Int>,
        val hasMore: Boolean,
    )

    @Test
    fun paging() = contractCases<PagingCase>("paging.json").forEach { case ->
        runTest {
            val server = case.server.toMutableList()
            val requested = mutableListOf<Int>()
            val pager = Pager<String>(case.pageSize, key = { it }) { page ->
                requested += page
                val from = (page - 1) * case.pageSize
                Page(server.drop(from).take(case.pageSize), hasMore = from + case.pageSize < server.size)
            }
            case.actions.forEach { action ->
                when (action[0]) {
                    "refresh" -> pager.refresh()
                    "more" -> pager.loadMore()
                    "insert" -> server.add(0, action[1])
                    "gone" -> {
                        server.remove(action[1])
                        pager.markGone(action[1])
                    }
                }
            }
            assertEquals(case.items, pager.state.value.items, case.name)
            assertEquals(case.requested, requested, case.name)
            assertEquals(case.hasMore, pager.state.value.hasMore, case.name)
        }
    }

    @Serializable
    private data class VersionCase(val name: String, val current: String, val latest: String, val minimum: String?, val skipped: String?, val advice: String)

    private class Skipped(var version: String?) : SkippedVersionStore {
        override fun load() = version
        override fun save(version: String) {
            this.version = version
        }
    }

    private fun source(fetch: suspend () -> VersionPolicy) = object : VersionSource {
        override suspend fun fetch() = fetch()
    }

    @Test
    fun versions() = contractCases<VersionCase>("version-check.json").forEach { case ->
        runTest {
            val update = VersionChecker(case.current, source { VersionPolicy(case.latest, case.minimum) }, Skipped(case.skipped)).check()
            assertEquals(case.advice, (update?.advice ?: UpdateAdvice.NONE).name.lowercase(), case.name)
        }
    }

    @Test
    fun versionCheckNeverBlocksStartup() = runTest {
        assertNull(VersionChecker("1.0.0", null, Skipped(null)).check())
        assertNull(VersionChecker("1.0.0", source { error("bad") }, Skipped(null)).check())
        assertNull(VersionChecker("1.0.0", source { kotlinx.coroutines.awaitCancellation() }, Skipped(null)).check())
        // 可以跳过一般的更新，必须更新的跳不过
        val skipped = Skipped(null)
        val checker = VersionChecker("1.0.0", source { VersionPolicy("1.1.0") }, skipped)
        checker.skip(checker.check()!!)
        assertEquals("1.1.0", skipped.version)
        assertNull(checker.check())
    }

    @Serializable
    private data class DelayCase(val failures: Int, val seconds: Int)

    @Test
    fun reconnectDelays() = contractCases<DelayCase>("reconnect-delay.json").forEach { assertEquals(it.seconds.seconds, reconnectDelay(it.failures)) }
}
