package com.mqttsnet.thinglinks.feature.parameter

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlin.coroutines.cancellation.CancellationException

/** 平台的系统参数。只能取到标记为“前端可见”的 */
public class ParameterRepository internal constructor(private val api: ApiClient) {
    /** 没有配置或者不可见的，结果里没有 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun load(keys: List<String>): Map<String, String> =
        api.request(HttpMethod.Post, "/oauth/anyone/parameter/findParamMapByKey", TYPE, body = JsonArray(keys.map(::JsonPrimitive)), retries = true)

    private companion object {
        val TYPE = MapSerializer(String.serializer(), String.serializer())
    }
}
