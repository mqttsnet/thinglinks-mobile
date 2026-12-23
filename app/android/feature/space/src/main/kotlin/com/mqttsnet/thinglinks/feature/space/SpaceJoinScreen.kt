package com.mqttsnet.thinglinks.feature.space

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.components.InvitationPreviewCard
import com.mqttsnet.thinglinks.feature.space.components.TenantStepCard
import com.mqttsnet.thinglinks.ui.FormCard
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.TipCard
import com.mqttsnet.thinglinks.ui.rememberNotice

/**
 * @param canType 没有企业时不能手动输入，因为只有邀请码时不知道是哪家企业的
 * @param onJoined 已经加入，打开这个空间。没有权限打开时不调用，留在这里提示
 */
@Composable
fun SpaceJoinScreen(model: SpaceJoinViewModel, canType: Boolean, onJoined: (id: String) -> Unit, onBack: () -> Unit) {
    val state by model.step.state.collectAsStateWithLifecycle()
    val text by model.text.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val joined by model.joined.collectAsStateWithLifecycle()
    val step = (state as? LoadState.Loaded)?.value
    LaunchedEffect(joined) { joined?.let(onJoined) }
    // 系统回收 App 后，内存里的邀请没有了，又不能手动输入，只能回去重新扫
    val lost = step == JoinStep.Input && !canType
    LaunchedEffect(lost) { if (lost) onBack() }
    // 手动输入的先退回输入框，不用重新填
    val editable = model.typed && (step is JoinStep.Tenant || step is JoinStep.Preview)
    val leave = if (editable) model::backToInput else onBack
    BackHandler(editable, model::backToInput)

    ScreenScaffold(
        stringResource(if (model.typed) UiR.string.space_join_title else R.string.space_join_action),
        onBack = leave,
        notice = rememberNotice(model.submission),
    ) {
        LoadStateContent(state, model.step::load) { current ->
            val busy = pending != null
            when (current) {
                JoinStep.Input -> TokenInput(text, busy, model::setText, model::next)
                is JoinStep.Tenant -> TenantStepCard(current.entry, busy, onEnter = { model.enter(current.entry) }, onCancel = leave)
                is JoinStep.Preview -> InvitationPreviewCard(current.invitation, busy, onJoin = { model.accept(current) })
                is JoinStep.Done -> TipCard(stringResource(R.string.space_join_done, current.space), icon = TLIcons.Check)
            }
        }
    }
}

@Composable
private fun TokenInput(text: String, busy: Boolean, onChange: (String) -> Unit, onNext: () -> Unit) {
    FormCard {
        TLTextField(stringResource(R.string.space_invite_code), text, onChange, placeholder = stringResource(R.string.space_join_placeholder))
        TLButton(stringResource(R.string.space_join_next), onNext, Modifier.fillMaxWidth(), enabled = text.isNotBlank(), loading = busy)
    }
}

@Preview
@Composable
private fun SpaceJoinPreview() = TLTheme { ScreenScaffold("用邀请码加入", onBack = {}) { TokenInput("t-1", busy = false, {}, {}) } }
