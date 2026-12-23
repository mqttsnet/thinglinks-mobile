package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.builtins.ListSerializer

public class SpaceRepository internal constructor(private val api: ApiClient) {
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun mine(): List<SpaceSummary> =
        api.request(HttpMethod.Get, "/mobile/space", ListSerializer(SpaceSummary.serializer()))

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun detail(id: String): SpaceDetail =
        api.request(HttpMethod.Get, "/mobile/space/$id", SpaceDetail.serializer())
}
