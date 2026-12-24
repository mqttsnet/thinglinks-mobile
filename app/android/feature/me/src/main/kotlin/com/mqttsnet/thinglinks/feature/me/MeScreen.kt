package com.mqttsnet.thinglinks.feature.me

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.me.components.ProfileCard
import com.mqttsnet.thinglinks.feature.me.components.TotalsCard
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.EnvironmentBadge
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.TipCard
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.rememberToast
import com.mqttsnet.thinglinks.ui.R as UiR

@Composable
fun MeScreen(title: String, model: MeViewModel, onOpenTenants: () -> Unit, onOpenSpaces: () -> Unit) {
    val state by model.me.state.collectAsStateWithLifecycle()
    val totals by model.totals.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val access by model.access.collectAsStateWithLifecycle()
    val canOpenSpaces = access.access.has(AppResource.SPACE)
    ReloadEffect(load = model.me::load)
    ReloadEffect(canOpenSpaces) { if (canOpenSpaces) model.totals.load() }
    ScreenScaffold(title, toast = rememberToast(model.submission), busy = pending == MeViewModel.RELOAD) {
        LoadStateContent(state, model.me::load, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { ProfileCard(it, onOpenTenants) }
        // 资料没有加载出来，也要能切换企业和退出登录
        if (state !is LoadState.Loaded) {
            TLCard { TLListRow(stringResource(R.string.me_tenant), onClick = onOpenTenants, leading = { IconBadge(TLIcons.Building) }) }
        }
        if (access.access.isEmpty) NoAccessCard(model::reloadAccess)
        if (canOpenSpaces) {
            LoadStateContent(totals, model.totals::load, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { TotalsCard(it) }
            TLCard { TLListRow(stringResource(R.string.me_spaces), onClick = onOpenSpaces, leading = { IconBadge(TLIcons.Layers) }) }
        }
        SignOutButton(model::signOut, enabled = pending == null, loading = pending == MeViewModel.SIGN_OUT)
        EnvironmentBadge()
    }
}

/** 企业没有给他开通功能时只有这一个标签，要在这里说明 */
@Composable
private fun NoAccessCard(onRefresh: () -> Unit) =
    TipCard(stringResource(R.string.access_empty_message), title = stringResource(R.string.access_empty_title), icon = TLIcons.Lock, warn = true) {
        TLButton(stringResource(UiR.string.common_refresh), onRefresh)
    }

@Preview
@Composable
private fun NoAccessCardPreview() = TLTheme { NoAccessCard {} }
