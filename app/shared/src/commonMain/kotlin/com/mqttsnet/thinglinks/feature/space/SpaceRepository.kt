package com.mqttsnet.thinglinks.feature.space

import com.mqttsnet.thinglinks.core.data.Page
import com.mqttsnet.thinglinks.core.data.Pager
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import io.ktor.http.encodeURLPathPart
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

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

    /** 转让后自己变为管理员 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun transfer(id: String, userId: String): Unit =
        api.execute(HttpMethod.Post, "$ROOT/$id/transfer", body = buildJsonObject { put("userId", userId) })

    /** 返回新房间的编号 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun createRoom(id: String, name: String): String =
        api.request(HttpMethod.Post, "$ROOT/$id/rooms", String.serializer(), body = buildJsonObject { put("roomName", name.trim()) })

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun renameRoom(id: String, roomId: String, name: String): Unit =
        api.execute(HttpMethod.Put, "$ROOT/$id/rooms/$roomId", body = buildJsonObject { put("roomName", name.trim()) })

    /** @param index 移到第几个，从 0 开始，其他房间依次顺延 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun moveRoom(id: String, roomId: String, index: Int): Unit =
        api.execute(HttpMethod.Put, "$ROOT/$id/rooms/$roomId", body = buildJsonObject { put("sortValue", index) })

    /** 里面的设备变为没有分配房间 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun deleteRoom(id: String, roomId: String): Unit = api.execute(HttpMethod.Delete, "$ROOT/$id/rooms/$roomId")

    /**
     * 企业名下还没有放进空间的设备，只包括我在企业里有权管理的。
     *
     * @param keyword 匹配设备标识的一部分，或完整的设备名称
     * @param page 从 1 开始
     */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun bindableDevices(id: String, keyword: String? = null, page: Int = 1): BindableDevices {
        val query = mapOf("keyword" to keyword?.trim()?.ifEmpty { null }, "current" to "$page", "size" to "$PAGE_SIZE")
        val result = api.request(HttpMethod.Get, "$ROOT/$id/bindable-devices", BindablePage.serializer(), query = query)
        return BindableDevices(result.records, hasMore = page * PAGE_SIZE < result.total)
    }

    /** 分页加载 [bindableDevices]。绑定成功后调用 [Pager.markGone]，这一项留在界面上，也不会漏掉后面的 */
    public fun bindablePager(id: String, keyword: String? = null): Pager<BindableDevice> =
        Pager(PAGE_SIZE, BindableDevice::deviceIdentification) { page -> bindableDevices(id, keyword, page).let { Page(it.devices, it.hasMore) } }

    @Serializable
    private data class BindablePage(val records: List<BindableDevice> = emptyList(), val total: Long = 0)

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun bindDevice(id: String, device: String): Unit =
        api.execute(HttpMethod.Post, "$ROOT/$id/devices", body = buildJsonObject { put("deviceIdentification", device) })

    /** 解绑网关时，它的子设备一起离开空间 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun unbindDevice(id: String, device: String): Unit = api.execute(HttpMethod.Delete, devicePath(id, device))

    /**
     * 名称和房间都以这次提交的为准，没有改的那项也要传。
     *
     * @param alias 为空时恢复显示设备原来的名称
     * @param roomId 为空表示不分配房间
     */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun updateDevice(id: String, device: String, alias: String?, roomId: String?) {
        val body = buildJsonObject {
            put("deviceAlias", alias?.trim().orEmpty())
            put("roomId", roomId)
        }
        api.execute(HttpMethod.Put, devicePath(id, device), body = body)
    }

    /** 网关的子设备 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun childDevices(id: String, gateway: String): List<SpaceDevice> =
        api.request(HttpMethod.Get, "${devicePath(id, gateway)}/children", ListSerializer(SpaceDevice.serializer()))

    /** 我在这个空间的常用设备，按我排的顺序 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun favorites(id: String): List<SpaceDevice> =
        api.request(HttpMethod.Get, "$ROOT/$id/favorites", ListSerializer(SpaceDevice.serializer()))

    /** @param devices 设备标识，按显示顺序整体保存，最多 [MAX_FAVORITES] 个 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun saveFavorites(id: String, devices: List<String>): Unit =
        api.execute(HttpMethod.Put, "$ROOT/$id/favorites", body = buildJsonObject { putJsonArray("deviceIdentifications") { devices.forEach { add(it) } } })

    /** @param minutes 有效期，5 分钟到 24 小时 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun invite(id: String, admin: Boolean, minutes: Int): SpaceInvitation {
        val body = buildJsonObject {
            put("memberType", if (admin) 1 else 0)
            put("expireMinutes", minutes)
        }
        return api.request(HttpMethod.Post, "$ROOT/$id/invitations", SpaceInvitation.serializer(), body = body)
    }

    /** 还能使用的邀请 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun invitations(id: String): List<SpaceInvitationRecord> =
        api.request(HttpMethod.Get, "$ROOT/$id/invitations", ListSerializer(SpaceInvitationRecord.serializer()))

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun revokeInvitation(id: String, invitationId: String): Unit = api.execute(HttpMethod.Delete, "$ROOT/$id/invitations/$invitationId")

    /** 查看当前企业里的空间邀请，不会加入。邀请属于其他企业时，要先加入并切换到那家企业 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun previewInvitation(token: String): SpaceInvitationPreview =
        api.request(HttpMethod.Get, "/mobile/anyone/spaceInvitation", SpaceInvitationPreview.serializer(), query = mapOf("token" to token.trim()))

    @Serializable
    private data class Accepted(val spaceId: String)

    /** 接受当前企业里的空间邀请，返回空间编号 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun acceptInvitation(token: String): String =
        api.request(HttpMethod.Post, "/mobile/anyone/spaceInvitation/accept", Accepted.serializer(), body = buildJsonObject { put("token", token.trim()) }).spaceId

    private fun form(name: String, address: String?, remark: String?): JsonObject = buildJsonObject {
        put("spaceName", name.trim())
        address?.trim()?.ifEmpty { null }?.let { put("fullName", it) }
        remark?.trim()?.ifEmpty { null }?.let { put("remark", it) }
    }

    /** 设备标识由设备厂商决定，可能带有特殊字符 */
    private fun devicePath(id: String, device: String) = "$ROOT/$id/devices/${device.encodeURLPathPart()}"

    public companion object {
        public const val MAX_FAVORITES: Int = 20
        private const val ROOT = "/mobile/space"
        private const val PAGE_SIZE = 20
    }
}
