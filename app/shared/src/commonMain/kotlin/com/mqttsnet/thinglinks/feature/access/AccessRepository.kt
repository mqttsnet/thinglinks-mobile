package com.mqttsnet.thinglinks.feature.access

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.menu.Menus
import com.mqttsnet.thinglinks.feature.menu.Router
import com.mqttsnet.thinglinks.feature.menu.menusOf
import com.mqttsnet.thinglinks.generated.APPLICATION_ID
import io.ktor.http.HttpMethod
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlin.coroutines.cancellation.CancellationException

public sealed interface AccessState {
    public data object Loading : AccessState

    /** @property menus 平台配置的菜单，已经去掉没有权限的 */
    public data class Ready(val access: Access, val menus: Menus) : AccessState
    public data class Failed(val error: ApiException) : AccessState
}

public class AccessRepository internal constructor(private val api: ApiClient) {
    @Serializable
    private data class Bootstrap(val resources: List<String>)

    @Serializable
    private data class Visible(val routerList: List<Router>? = null)

    private val current = MutableStateFlow<AccessState>(AccessState.Loading)
    internal var onChange: (AccessState) -> Unit = {}
    public val state: StateFlow<AccessState> = current.asStateFlow()

    init {
        // 界面看到新企业时，不能还留着上一家企业的权限
        api.onSessionChange { before, after, _ -> if (before?.tenantId != after?.tenantId) publish(AccessState.Loading) }
    }

    /** 根页面运行一次。切换企业、接口返回没有权限时自动重新获取，管理员改了授权不用重新登录。 */
    @Throws(CancellationException::class)
    public suspend fun keepUpdated() {
        api.session.map { it?.tenantId }.distinctUntilChanged().collectLatest { tenant ->
            publish(AccessState.Loading)
            if (tenant == null) return@collectLatest
            load()
            api.forbidden.collect { load() }
        }
    }

    /**
     * 重新获取期间保留旧结果；已有结果时，失败了也继续用旧结果，避免断网时整个界面消失。
     *
     * @return 失败的原因，成功时为 null
     */
    @Throws(CancellationException::class)
    public suspend fun load(): ApiException? {
        if (current.value is AccessState.Failed) publish(AccessState.Loading)
        val tenant = api.session.value?.tenantId

        // 等待时换了企业，这次的结果就作废
        fun stale() = api.session.value?.tenantId != tenant
        return try {
            val (codes, routers) = coroutineScope {
                val routers = async { routersOrNull() }
                resources().toSet() to routers.await()
            }
            if (!stale()) publish(AccessState.Ready(Access(codes), menusOf(routers, codes)))
            null
        } catch (error: ApiException) {
            if (!stale() && current.value !is AccessState.Ready) publish(AccessState.Failed(error))
            error
        }
    }

    /** 有权限的资源编码，和网关放行接口用的是同一份 */
    internal suspend fun resources(): List<String> = api.request(HttpMethod.Get, "/mobile/anyone/bootstrap", Bootstrap.serializer()).resources

    internal suspend fun routers(): List<Router> =
        api.request(HttpMethod.Get, "/oauth/anyone/visible/resource", Visible.serializer(), query = mapOf("applicationId" to APPLICATION_ID)).routerList.orEmpty()

    /** 菜单配置只影响名称和顺序，取不到时用自带的，不能让用户进不去。原因由请求层记日志 */
    private suspend fun routersOrNull() = try {
        routers()
    } catch (_: ApiException) {
        null
    }

    private fun publish(state: AccessState) {
        current.value = state
        onChange(state)
    }
}
