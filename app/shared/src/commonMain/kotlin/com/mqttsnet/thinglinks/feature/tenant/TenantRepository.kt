package com.mqttsnet.thinglinks.feature.tenant

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.session.Session
import io.ktor.http.HttpMethod
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlin.coroutines.cancellation.CancellationException

/** 服务端称“租户”，界面统一叫“企业”。这些接口在还没有企业时也能用。 */
public class TenantRepository internal constructor(private val api: ApiClient) {
    @Serializable
    private data class Mine(val tenantList: List<Tenant>? = null)

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun mine(): List<Tenant> =
        api.request(HttpMethod.Get, "/oauth/anyone/findCompanyDept", Mine.serializer()).tenantList.orEmpty()

    @Throws(ApiException::class, CancellationException::class)
    public suspend fun joinable(keyword: String? = null): List<JoinableTenant> =
        api.request(HttpMethod.Get, "/system/anyone/joinableTenants", ListSerializer(JoinableTenant.serializer()), query = mapOf("keyword" to keyword?.trim()?.ifEmpty { null }))

    /** 扫到其他企业的邀请时，先看要不要加入或切换 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun entryTo(id: String): TenantEntry {
        val mine = mine()
        // 自助加入的列表有数量上限，只用来查名称
        val joinable = if (mine.any { it.id == id }) emptyList() else joinable()
        return tenantEntry(id, api.session.value?.tenantId, mine, joinable)
    }

    /** 加入后直接进入这家企业。第一次加入的企业由服务端设为默认 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun join(id: String) {
        api.execute(HttpMethod.Post, "/base/anyone/joinTenant", query = mapOf("tenantId" to id))
        enter(id)
    }

    /** 切换企业会换一组新的令牌 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun enter(id: String): Unit =
        api.replaceSession { api.request(HttpMethod.Put, "/oauth/anyone/switchTenantAndOrg", Session.serializer(), query = mapOf("tenantId" to id)) }

    /** 下次登录直接进入的企业 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun setDefault(id: String): Unit =
        api.execute(HttpMethod.Put, "/base/anyone/updateDefaultTenant", query = mapOf("tenantId" to id))
}
