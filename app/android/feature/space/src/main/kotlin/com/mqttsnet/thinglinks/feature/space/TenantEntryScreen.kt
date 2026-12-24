package com.mqttsnet.thinglinks.feature.space

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.components.TenantStepCard
import com.mqttsnet.thinglinks.feature.tenant.TenantEntry
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.ScreenScaffold

/**
 * 扫到的邀请属于其他企业，先切换或加入那家企业。停用时只能说明原因
 *
 * @param onCancel 返回也会调用，不再打开这个邀请
 */
@Composable
fun TenantEntryScreen(state: LoadState<TenantEntry>, busy: Boolean, toast: TLToastState, onRetry: () -> Unit, onEnter: (TenantEntry) -> Unit, onCancel: () -> Unit) {
    BackHandler(onBack = onCancel)
    ScreenScaffold(stringResource(R.string.space_join_action), onBack = onCancel, toast = toast) {
        LoadStateContent(state, onRetry) { entry -> TenantStepCard(entry, busy, onEnter = { onEnter(entry) }, onCancel) }
    }
}

@Preview
@Composable
private fun TenantEntryPreview() = TLTheme {
    TenantEntryScreen(LoadState.Loaded(TenantEntry("8", TenantStep.SWITCH, "示例园区")), busy = false, rememberToastState(), {}, {}, {})
}
