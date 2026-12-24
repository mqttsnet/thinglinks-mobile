package com.mqttsnet.thinglinks.feature.dict

import com.mqttsnet.thinglinks.core.data.LocalCache
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** 平台的数据字典。企业可以改自己的字典，所以每家企业分开存 */
public class DictRepository internal constructor(private val api: ApiClient, private val cache: LocalCache, private val time: TimeSource = TimeSource.Monotonic) {
    private class Loaded(val items: List<DictItem>, val at: TimeMark)

    private val loaded = mutableMapOf<String, Loaded>()

    init {
        api.onSessionChange { before, after, _ -> if (before?.tenantId != after?.tenantId) loaded.clear() }
    }

    /** 一种字典的全部项，按平台的顺序。没有这种字典时是空的 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun items(type: String): List<DictItem> = load(listOf(type)).getValue(type)

    /** 一次取几种，页面要用到几种时比分开取快。半小时内取过的不再请求，断网时用上次的 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun load(types: List<String>): Map<String, List<DictItem>> {
        val missing = types.filter { type -> loaded[type]?.at?.elapsedNow().let { it == null || it > FRESH } }
        if (missing.isNotEmpty()) fetch(missing)
        return types.associateWith { loaded[it]?.items.orEmpty() }
    }

    private suspend fun fetch(types: List<String>) {
        val tenant = api.session.value?.tenantId
        val result = try {
            api.request(HttpMethod.Post, "/oauth/anyUser/dict/findDictItemByType", WIRE, body = JsonArray(types.map(::JsonPrimitive)), retries = true)
        } catch (error: ApiException) {
            // 有旧的就先用旧的，不更新时间，下次再取
            if (types.all { it in loaded }) return
            types.associateWith { cache.read(keyOf(it), ITEMS) ?: throw error }
        }
        // 等待时换了企业，这次的结果就作废
        if (api.session.value?.tenantId != tenant) return
        for (type in types) {
            val items = result[type].orEmpty()
            loaded[type] = Loaded(items, time.markNow())
            cache.write(keyOf(type), ITEMS, items)
        }
    }

    private fun keyOf(type: String) = "dict/$type"

    private companion object {
        val FRESH = 30.minutes
        val ITEMS = ListSerializer(DictItem.serializer())
        val WIRE = MapSerializer(String.serializer(), ITEMS)
    }
}
