package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

public class SpaceRepository internal constructor(private val api: ApiClient) {
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun mine(): List<SpaceSummary> = api.request(HttpMethod.Get, ROOT, ListSerializer(SpaceSummary.serializer()))

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun detail(id: String): SpaceDetail = api.request(HttpMethod.Get, "$ROOT/$id", SpaceDetail.serializer())

    /** 返回新空间的编号 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun create(name: String, address: String? = null, remark: String? = null): String =
        api.request(HttpMethod.Post, ROOT, String.serializer(), body = form(name, address, remark))

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun update(id: String, name: String, address: String? = null, remark: String? = null): Unit =
        api.execute(HttpMethod.Put, "$ROOT/$id", body = form(name, address, remark))

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun delete(id: String): Unit = api.execute(HttpMethod.Delete, "$ROOT/$id")

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun leave(id: String): Unit = api.execute(HttpMethod.Post, "$ROOT/$id/leave")

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun setAdmin(id: String, userId: String, admin: Boolean): Unit =
        api.execute(HttpMethod.Put, "$ROOT/$id/members/$userId", body = buildJsonObject { put("memberType", if (admin) 1 else 0) })

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun removeMember(id: String, userId: String): Unit = api.execute(HttpMethod.Delete, "$ROOT/$id/members/$userId")

    /** @param minutes 有效期，5 分钟到 24 小时 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun invite(id: String, admin: Boolean, minutes: Int): SpaceInvitation {
        val body = buildJsonObject {
            put("memberType", if (admin) 1 else 0)
            put("expireMinutes", minutes)
        }
        return api.request(HttpMethod.Post, "$ROOT/$id/invitations", SpaceInvitation.serializer(), body = body)
    }

    @Serializable
    private data class Accepted(val spaceId: String)

    /** 接受当前企业里的空间邀请，返回空间编号。邀请属于其他企业时，要先加入并切换到那家企业 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun acceptInvitation(token: String): String =
        api.request(HttpMethod.Post, "/mobile/anyone/spaceInvitation/accept", Accepted.serializer(), body = buildJsonObject { put("token", token.trim()) }).spaceId

    private fun form(name: String, address: String?, remark: String?): JsonObject = buildJsonObject {
        put("spaceName", name.trim())
        address?.trim()?.ifEmpty { null }?.let { put("fullName", it) }
        remark?.trim()?.ifEmpty { null }?.let { put("remark", it) }
    }

    private companion object {
        const val ROOT = "/mobile/space"
    }
}
