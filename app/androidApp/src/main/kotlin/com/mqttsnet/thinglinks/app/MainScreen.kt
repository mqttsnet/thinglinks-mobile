package com.mqttsnet.thinglinks.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.me.MeEntry
import com.mqttsnet.thinglinks.feature.me.MeScreen
import com.mqttsnet.thinglinks.feature.me.MeViewModel
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.access

/** “我的”不由平台配置：切换企业和退出登录在这里，不受权限限制 */
private const val ME = "me"

/** 按平台配置的菜单显示标签，还没有权限时说明原因 */
@Composable
internal fun MainScreen(model: MainViewModel, scope: TabScope, onOpen: (route: String) -> Unit, onOpenTenants: () -> Unit) {
    val state by model.access.collectAsStateWithLifecycle()
    val menus = (state as? AccessState.Ready)?.menus ?: return AccessPendingScreen(state, model, onOpenTenants)
    val tabs = menus.tabs.mapNotNull { menu ->
        val page = MenuPages[menu.resource] as? MenuPage.Tab ?: return@mapNotNull null
        TabItem(menu.code, menu.titleOn(page), menu.iconOn(page)) { page.content(scope, it) }
    }
    val entries = menus.entries.mapNotNull { menu ->
        val page = MenuPages[menu.resource]
        val link = menu.link
        val target = when {
            page is MenuPage.Entry -> MeEntry.Target.Page { onOpen(page.route) }
            link != null -> MeEntry.Target.Link(link)
            else -> return@mapNotNull null
        }
        MeEntry(menu.titleOn(page), menu.iconOn(page), target)
    }
    val me = TabItem(ME, stringResource(R.string.tab_me), TLIcons.User) { title ->
        MeScreen(title, viewModel { MeViewModel(scope.client) }, entries, onOpenTenants, onOpenAbout = { onOpen(ABOUT) })
    }
    TabHost(tabs + me)
}

/** 权限还没取到或获取失败。失败时没有标签页，所以这里要能切换企业和退出登录 */
@Composable
private fun AccessPendingScreen(state: AccessState, model: MainViewModel, onOpenTenants: () -> Unit) {
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val error = (state as? AccessState.Failed)?.error
    RecoverEffect { if (error?.kind == ApiErrorKind.OFFLINE) model.reload() }
    ScreenScaffold(title = null) {
        LoadStateContent(if (error == null) LoadState.Loading else LoadState.Failed(error), model::reload) {}
        if (error == null) return@ScreenScaffold
        TLButton(stringResource(R.string.tenant_list_title), onOpenTenants, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
        SignOutButton(model::signOut, loading = pending != null)
    }
}
