package com.mqttsnet.thinglinks.app

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.alarm.AlarmListScreen
import com.mqttsnet.thinglinks.feature.device.DeviceListScreen
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.feature.home.HomeScreen
import com.mqttsnet.thinglinks.feature.home.HomeViewModel
import com.mqttsnet.thinglinks.feature.me.MeScreen
import com.mqttsnet.thinglinks.feature.me.MeViewModel
import com.mqttsnet.thinglinks.feature.tenant.R as TenantR
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.access

/** @param resources 有其中任意一个就显示，没有写的始终显示 */
private enum class Tab(val route: String, @StringRes val title: Int, @DrawableRes val icon: Int, vararg val resources: AppResource) {
    Home("home", R.string.tab_home, TLIcons.Home, AppResource.HOME, AppResource.SPACE),
    Device("device", R.string.tab_device, TLIcons.Devices, AppResource.DEVICE),
    Alarm("alarm", R.string.tab_alarm, TLIcons.Bell, AppResource.ALARM),

    /** 切换企业和退出登录在这里，不受资源权限限制 */
    Me("me", R.string.tab_me, TLIcons.User),
}

/** 按权限显示标签页，还没有权限时说明原因 */
@Composable
internal fun MainScreen(
    client: ThingLinks,
    model: MainViewModel,
    homeSpace: HomeSpaceStore,
    home: HomeRoutes,
    onOpenTenants: () -> Unit,
    onOpenSpaces: () -> Unit,
) {
    val state by model.access.collectAsStateWithLifecycle()
    if (state !is AccessState.Ready) return AccessPendingScreen(state, model, onOpenTenants)
    val tabs = Tab.entries.filter { tab -> tab.resources.isEmpty() || tab.resources.any(state.access::has) }
    // 可用的标签变了就重建，避免停在已经没有权限的标签上
    key(tabs) {
        TabScreen(tabs) { tab ->
            val title = stringResource(tab.title)
            when (tab) {
                Tab.Home -> HomeScreen(title, viewModel { HomeViewModel(client, homeSpace) }, home)
                Tab.Device -> DeviceListScreen(title)
                Tab.Alarm -> AlarmListScreen(title)
                Tab.Me -> MeScreen(title, viewModel { MeViewModel(client) }, onOpenTenants, onOpenSpaces)
            }
        }
    }
}

@Composable
private fun TabScreen(tabs: List<Tab>, content: @Composable (Tab) -> Unit) {
    val navigation = rememberNavController()
    val current by navigation.currentBackStackEntryAsState()
    Scaffold(
        bottomBar = {
            if (tabs.size > 1) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current?.destination?.route == tab.route,
                            onClick = {
                                navigation.navigate(tab.route) {
                                    popUpTo(navigation.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.title)) },
                        )
                    }
                }
            }
        },
    ) { insets ->
        NavHost(navigation, startDestination = tabs.first().route, Modifier.padding(insets).consumeWindowInsets(insets)) {
            tabs.forEach { tab -> composable(tab.route) { content(tab) } }
        }
    }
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
        TLButton(stringResource(TenantR.string.tenant_list_title), onOpenTenants, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
        SignOutButton(model::signOut, loading = pending != null)
    }
}
