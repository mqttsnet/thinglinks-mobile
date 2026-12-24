package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.data.CacheStore
import com.mqttsnet.thinglinks.core.data.LocalCache
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiClient.Companion.configure
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.dict.DictRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.hours
import kotlin.time.TestTimeSource

/** 菜单和字典都由平台配置，取不到时不能影响使用 */
class PlatformConfigTest {
    private object Store : SessionStore {
        override fun load() = Session("t", "r", "7")
        override fun save(session: Session?) = Unit
    }

    private class MemoryCache : CacheStore {
        val values = mutableMapOf<String, String>()
        override fun read(key: String) = values[key]
        override fun write(key: String, value: String?) {
            if (value == null) values -= key else values[key] = value
        }
        override fun clear() = values.clear()
    }

    /** [reply] 返回 null 表示断网 */
    private fun api(reply: (path: String) -> String?): ApiClient {
        val http = HttpClient(
            MockEngine { request ->
                respond("""{"code":0,"data":${reply(request.url.encodedPath) ?: error("offline")}}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
            },
        ) { configure() }
        return ApiClient(ClientConfig("http://test", "id", "secret"), Store, http, retryDelays = emptyList())
    }

    @Test
    fun usesBuiltInMenusWhenConfigurationFails() = runTest {
        val client = ThingLinks(api { path -> if (path.endsWith("/bootstrap")) """{"resources":["mobile:alarm","mobile:home"]}""" else null })
        client.access.load()
        assertEquals(listOf("mobile:home", "mobile:alarm"), assertIs<AccessState.Ready>(client.access.state.value).menus.tabs.map { it.code })
    }

    @Test
    fun keepsDictionariesForAWhileAndOffline() = runTest {
        var requests = 0
        var online = true
        val time = TestTimeSource()
        val store = MemoryCache()
        val api = api {
            requests++
            """{"LEVEL":[{"key":"1","name":"严重"}]}""".takeIf { online }
        }
        val session = Session("t", "r", "7")
        val dicts = DictRepository(api, LocalCache(store, session), time)
        repeat(2) { assertEquals(listOf("1"), dicts.items("LEVEL").map { it.key }) }
        assertEquals(1, requests)

        online = false
        time += 1.hours
        assertEquals(listOf("1"), dicts.items("LEVEL").map { it.key }, "过期后断网，继续用旧的")
        assertEquals(listOf("1"), DictRepository(api, LocalCache(store, session), time).items("LEVEL").map { it.key }, "重新打开 App 时断网，用本地缓存")
        assertFailsWith<ApiException> { dicts.items("OTHER") }
    }
}
