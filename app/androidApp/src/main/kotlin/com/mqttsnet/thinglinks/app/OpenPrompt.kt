package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.tenant.TenantEntry
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import kotlinx.coroutines.CoroutineScope

/** 打开目标之前，要用户决定的事 */
sealed interface OpenPrompt {
    /** 当前页面有没保存的内容。[leave] 表示用户同意离开 */
    class Discard(val leave: () -> Unit) : OpenPrompt

    /**
     * 目标属于其他企业，由用户确认切换或加入。停用时只能说明原因
     *
     * @param scope 目标变了就取消。已经发出的切换不会撤回，但不再接着打开
     */
    class Tenant(private val client: ThingLinks, scope: CoroutineScope, id: String) : OpenPrompt {
        val entry = Loader(scope) { client.tenants.entryTo(id) }
        val submission = Submission(scope)

        init {
            entry.load()
        }

        /** 成功后登录态会变，根页面重建，再接着打开 */
        fun enter(tenant: TenantEntry) = submission.launch {
            try {
                if (tenant.step == TenantStep.JOIN) client.tenants.join(tenant.id) else client.tenants.enter(tenant.id)
            } catch (error: ApiException) {
                // 可能已经加入，只是没有切换过去，再看一次还差哪一步
                entry.load()
                throw error
            }
        }
    }
}

/** 打开目标的过程中，要告诉用户的事 */
sealed interface OpenNotice {
    data object NotMine : OpenNotice
    data object MessagesSoon : OpenNotice
    data object DeviceClaimSoon : OpenNotice

    /** 确认之后又被移出了企业。通知不能让用户去加入企业 */
    data object TenantLeft : OpenNotice
    data class TenantDisabled(val name: String?) : OpenNotice
    data class TenantSwitched(val name: String?) : OpenNotice

    /** 断网或服务端给出的原因 */
    data class Failed(val message: String) : OpenNotice
}
