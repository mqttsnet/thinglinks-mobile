package com.mqttsnet.thinglinks.feature.me

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.rememberNotice

@Composable
fun MeScreen(title: String, model: MeViewModel, onOpenTenants: () -> Unit) {
    val state by model.me.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val access by model.access.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.me.load() }
    ScreenScaffold(title, notice = rememberNotice(model.submission), busy = pending == MeViewModel.RELOAD) {
        // 企业没有给他开通功能时只有这一个标签，要在这里说明
        if (access.access.isEmpty) {
            TLStateView(
                TLStateKind.Forbidden,
                title = stringResource(R.string.access_empty_title),
                message = stringResource(R.string.access_empty_message),
                action = stringResource(UiR.string.common_refresh),
                onAction = model::reloadAccess,
            )
        }
        LoadStateContent(state, model.me::load) { me ->
            val mobile = me.user.mobile?.masked()
            TLCard { TLListRow(me.user.nickName ?: mobile.orEmpty(), detail = mobile, leading = { RowIcon(TLIcons.User) }) }
        }
        // 资料没有加载出来，也要能切换企业和退出登录
        TLCard {
            TLListRow(
                stringResource(R.string.me_tenant),
                detail = (state as? LoadState.Loaded)?.value?.tenantName,
                onClick = onOpenTenants,
                leading = { RowIcon(TLIcons.Building) },
            )
        }
        SignOutButton(model::signOut, enabled = pending == null, loading = pending == MeViewModel.SIGN_OUT)
    }
}

@Composable
private fun RowIcon(icon: Int) = Icon(painterResource(icon), contentDescription = null, tint = TLTheme.colors.brand)

/** 只留前 3 位和后 4 位 */
private fun String.masked() = replace(Regex("^(\\d{3})\\d+(\\d{4})$"), "$1****$2")
