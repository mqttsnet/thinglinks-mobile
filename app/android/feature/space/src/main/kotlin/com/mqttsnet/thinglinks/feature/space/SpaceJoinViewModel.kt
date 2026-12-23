package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.tenant.TenantEntry
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.access
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

/** 加入空间走到哪一步 */
sealed interface JoinStep {
    /** 手动输入邀请码 */
    data object Input : JoinStep

    /** 邀请属于其他企业，要先切换或加入那家企业。停用时只能说明原因 */
    data class Tenant(val entry: TenantEntry) : JoinStep

    data class Preview(val token: String, val invitation: SpaceInvitationPreview) : JoinStep

    /** 已经加入，但企业没有给我开通首页和空间，打不开这个空间 */
    data class Done(val space: String) : JoinStep
}

/**
 * 扫码或手动输入邀请码后加入空间。
 *
 * @param pending 要换企业才能打开的邀请。换企业会重建所有页面，所以交给比页面活得久的一方保管，
 * 进入新企业后由新的页面取走。只能放在内存里，不写磁盘和日志
 */
class SpaceJoinViewModel(private val client: ThingLinks, private val pending: MutableStateFlow<SpaceInvitationCode?>) : ViewModel() {
    private var code = pending.value.also { pending.value = null }

    /** 从输入邀请码开始，而不是扫码进来的 */
    val typed = code == null
    val step = Loader(viewModelScope) { code?.let { resolve(it) } ?: JoinStep.Input }
    val submission = Submission(viewModelScope)
    private val mutableText = MutableStateFlow("")
    val text = mutableText.asStateFlow()
    private val mutableJoined = MutableStateFlow<String?>(null)

    /** 已经加入，要打开的空间编号 */
    val joined = mutableJoined.asStateFlow()

    init {
        step.load()
    }

    fun setText(text: String) {
        mutableText.value = text
    }

    /** 贴进来的也可能是二维码的内容，这时要看它属于哪家企业 */
    fun next() = submission.launch {
        val scanned = SpaceInvitationCode.parse(text.value)
        code = scanned
        step.show(if (scanned == null) preview(text.value) else resolve(scanned))
    }

    fun backToInput() {
        code = null
        step.show(JoinStep.Input)
    }

    /** 切换或加入成功后登录态会变，根页面重建，由新的页面接着预览 */
    fun enter(entry: TenantEntry) = submission.launch {
        pending.value = code
        try {
            if (entry.step == TenantStep.JOIN) client.tenants.join(entry.id) else client.tenants.enter(entry.id)
        } catch (error: ApiException) {
            pending.value = null
            // 可能已经加入，只是没有切换过去，再看一次还差哪一步
            step.load()
            throw error
        }
    }

    fun accept(preview: JoinStep.Preview) = submission.launch {
        val id = client.spaces.acceptInvitation(preview.token)
        // 刚换过企业时，权限可能还在加载
        val access = client.access.state.first { it !is AccessState.Loading }.access
        if (access.has(AppResource.HOME) || access.has(AppResource.SPACE)) mutableJoined.value = id else step.show(JoinStep.Done(preview.invitation.spaceName))
    }

    /** 换企业的过程中离开了页面，不能等下次进入企业时又打开 */
    override fun onCleared() {
        if (client.session.value?.tenantId != pending.value?.tenantId) pending.value = null
    }

    private suspend fun resolve(code: SpaceInvitationCode): JoinStep {
        val entry = client.tenants.entryTo(code.tenantId)
        return if (entry.step == TenantStep.NONE) preview(code.token) else JoinStep.Tenant(entry)
    }

    private suspend fun preview(token: String) = JoinStep.Preview(token, client.spaces.previewInvitation(token))
}
