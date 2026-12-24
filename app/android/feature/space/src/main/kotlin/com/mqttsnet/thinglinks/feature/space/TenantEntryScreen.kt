package com.mqttsnet.thinglinks.feature.space

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.components.TenantStepCard
import com.mqttsnet.thinglinks.feature.tenant.TenantEntry
import com.mqttsnet.thinglinks.feature.tenant.TenantStep
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.Notice
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.rememberNotice

/**
 * 扫到的邀请属于其他企业，先切换或加入那家企业。停用时只能说明原因
 *
 * @param onCancel 返回也会调用，不再打开这个邀请
 */
@Composable
fun TenantEntryScreen(state: LoadState<TenantEntry>, busy: Boolean, notice: Notice, onRetry: () -> Unit, onEnter: (TenantEntry) -> Unit, onCancel: () -> Unit) {
    BackHandler(onBack = onCancel)
    ScreenScaffold(stringResource(R.string.space_join_action), onBack = onCancel, notice = notice) {
        LoadStateContent(state, onRetry) { entry -> TenantStepCard(entry, busy, onEnter = { onEnter(entry) }, onCancel) }
    }
}

@Preview
@Composable
private fun TenantEntryPreview() = TLTheme {
    TenantEntryScreen(LoadState.Loaded(TenantEntry("8", TenantStep.SWITCH, "示例园区")), busy = false, rememberNotice(), {}, {}, {})
}
