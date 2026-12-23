package com.mqttsnet.thinglinks.feature.tenant

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.session.Session
import io.ktor.http.HttpMethod
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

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

    /** 加入后直接进入这家企业。第一次加入的企业由服务端设为默认 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun join(id: String) {
        api.execute(HttpMethod.Post, "/base/anyone/joinTenant", query = mapOf("tenantId" to id))
        enter(id)
    }

    /** 切换企业会换一组新的令牌 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun enter(id: String): Unit =
        api.update(api.request(HttpMethod.Put, "/oauth/anyone/switchTenantAndOrg", Session.serializer(), query = mapOf("tenantId" to id)))

    /** 下次登录直接进入的企业 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun setDefault(id: String): Unit =
        api.execute(HttpMethod.Put, "/base/anyone/updateDefaultTenant", query = mapOf("tenantId" to id))
}
