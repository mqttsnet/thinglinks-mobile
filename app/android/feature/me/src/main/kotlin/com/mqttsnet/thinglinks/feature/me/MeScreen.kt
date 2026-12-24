package com.mqttsnet.thinglinks.feature.me

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.me.components.LanguageRow
import com.mqttsnet.thinglinks.feature.me.components.ProfileCard
import com.mqttsnet.thinglinks.feature.me.components.TotalsCard
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.EnvironmentBadge
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.LocalAccess
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.TipCard
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.rememberLinkOpener
import com.mqttsnet.thinglinks.ui.rememberToast

/** @param entries 平台配置的入口，按顺序显示 */
@Composable
fun MeScreen(title: String, model: MeViewModel, entries: List<MeEntry>, onOpenTenants: () -> Unit, onOpenAbout: () -> Unit) {
    val state by model.me.state.collectAsStateWithLifecycle()
    val totals by model.totals.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val access = LocalAccess.current
    val hasSpaces = access.has(AppResource.SPACE)
    val toast = rememberToast(model.submission)
    ReloadEffect(load = model.me::load)
    ReloadEffect(hasSpaces) { if (hasSpaces) model.totals.load() }
    ScreenScaffold(title, toast = toast, busy = pending == MeViewModel.RELOAD) {
        LoadStateContent(state, model.me::load, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { ProfileCard(it, onOpenTenants) }
        // 资料没有加载出来，也要能切换企业和退出登录
        if (state !is LoadState.Loaded) {
            TLCard { TLListRow(stringResource(R.string.me_tenant), onClick = onOpenTenants, leading = { IconBadge(TLIcons.Building) }) }
        }
        if (access.isEmpty) NoAccessCard(model::reloadAccess)
        if (hasSpaces) LoadStateContent(totals, model.totals::load, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { TotalsCard(it) }
        if (entries.isNotEmpty()) EntriesCard(entries, rememberLinkOpener(toast))
        TLCard {
            LanguageRow()
            TLListRow(stringResource(R.string.about_title), onClick = onOpenAbout, leading = { IconBadge(TLIcons.Info) })
        }
        SignOutButton(model::signOut, enabled = pending == null, loading = pending == MeViewModel.SIGN_OUT)
        EnvironmentBadge()
    }
}

@Composable
private fun EntriesCard(entries: List<MeEntry>, openLink: (String) -> Unit) = TLCard {
    entries.forEach { entry ->
        val open = {
            when (val target = entry.target) {
                is MeEntry.Target.Page -> target.open()
                is MeEntry.Target.Link -> openLink(target.url)
            }
        }
        TLListRow(entry.title, onClick = open, leading = { IconBadge(entry.icon) })
    }
}

/** 企业没有给他开通功能时只有这一个标签，要在这里说明 */
@Composable
private fun NoAccessCard(onRefresh: () -> Unit) =
    TipCard(stringResource(R.string.access_empty_message), title = stringResource(R.string.access_empty_title), icon = TLIcons.Lock, warn = true) {
        TLButton(stringResource(R.string.common_refresh), onRefresh)
    }

@Preview
@Composable
private fun MeCardsPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        NoAccessCard {}
        EntriesCard(listOf(MeEntry("空间", TLIcons.Layers, MeEntry.Target.Page {}), MeEntry("帮助中心", TLIcons.Link, MeEntry.Target.Link("https://example.com")))) {}
    }
}
