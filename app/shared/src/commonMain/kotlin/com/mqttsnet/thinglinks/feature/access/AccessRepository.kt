package com.mqttsnet.thinglinks.feature.access

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import io.ktor.http.HttpMethod
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

public sealed interface AccessState {
    public data object Loading : AccessState
    public data class Ready(val access: Access) : AccessState
    public data class Failed(val error: ApiException) : AccessState
}

public class AccessRepository internal constructor(private val api: ApiClient) {
    @Serializable
    private data class Bootstrap(val resources: List<String>)

    private val current = MutableStateFlow<AccessState>(AccessState.Loading)
    public val state: StateFlow<AccessState> = current.asStateFlow()

    /** 根页面运行一次。切换企业、接口返回没有权限时自动重新获取，管理员改了授权不用重新登录。 */
    @Throws(CancellationException::class)
    public suspend fun keepUpdated() {
        api.session.map { it?.tenantId }.distinctUntilChanged().collectLatest { tenant ->
            current.value = AccessState.Loading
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
        if (current.value is AccessState.Failed) current.value = AccessState.Loading
        return try {
            current.value = AccessState.Ready(Access(api.request(HttpMethod.Get, BOOTSTRAP, Bootstrap.serializer()).resources.toSet()))
            null
        } catch (error: ApiException) {
            if (current.value !is AccessState.Ready) current.value = AccessState.Failed(error)
            error
        }
    }

    private companion object {
        const val BOOTSTRAP = "/mobile/anyone/bootstrap"
    }
}
