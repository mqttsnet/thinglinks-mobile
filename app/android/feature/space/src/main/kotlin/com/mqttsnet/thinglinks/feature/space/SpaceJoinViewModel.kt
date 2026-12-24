package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.open.OpenTarget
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

    data class Preview(val token: String, val invitation: SpaceInvitationPreview) : JoinStep

    /** 已经加入，但企业没有给我开通首页和空间，打不开这个空间 */
    data class Done(val space: String) : JoinStep
}

/**
 * 预览邀请并加入空间。邀请都属于当前企业，其他企业的由根页面先切换，再打开这里。
 *
 * @param code 扫到的邀请，手动输入时为 null
 */
class SpaceJoinViewModel(private val client: ThingLinks, code: SpaceInvitationCode?) : ViewModel() {
    /** 从输入邀请码开始，而不是扫码进来的 */
    val typed = code == null
    val step = Loader(viewModelScope) { if (code == null) JoinStep.Input else preview(code.token) }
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

    /** 贴进来的也可能是二维码的内容。属于其他企业时交给根页面处理，用户取消后还能回到这里 */
    fun next() = submission.launch {
        val scanned = SpaceInvitationCode.parse(text.value)
        if (scanned != null && scanned.tenantId != client.session.value?.tenantId) {
            client.pending.offer(OpenTarget.Invitation(scanned))
        } else {
            step.show(preview(scanned?.token ?: text.value))
        }
    }

    fun backToInput() = step.show(JoinStep.Input)

    fun accept(preview: JoinStep.Preview) = submission.launch {
        val id = client.spaces.acceptInvitation(preview.token)
        // 刚换过企业时，权限可能还在加载
        val access = client.access.state.first { it !is AccessState.Loading }.access
        if (access.has(AppResource.HOME) || access.has(AppResource.SPACE)) mutableJoined.value = id else step.show(JoinStep.Done(preview.invitation.spaceName))
    }

    private suspend fun preview(token: String) = JoinStep.Preview(token, client.spaces.previewInvitation(token))
}
