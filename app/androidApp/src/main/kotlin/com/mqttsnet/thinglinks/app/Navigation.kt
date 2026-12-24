package com.mqttsnet.thinglinks.app

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.feature.scan.ScanScreen
import com.mqttsnet.thinglinks.feature.space.SpaceJoinScreen
import com.mqttsnet.thinglinks.feature.space.SpaceJoinViewModel
import com.mqttsnet.thinglinks.feature.tenant.JoinTenantScreen
import com.mqttsnet.thinglinks.feature.tenant.JoinTenantViewModel
import com.mqttsnet.thinglinks.feature.tenant.NoTenantScreen
import com.mqttsnet.thinglinks.feature.tenant.NoTenantViewModel
import com.mqttsnet.thinglinks.feature.tenant.TenantListScreen
import com.mqttsnet.thinglinks.feature.tenant.TenantListViewModel
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.ProvideAccess
import com.mqttsnet.thinglinks.ui.dict.DictStore
import com.mqttsnet.thinglinks.ui.dict.LocalDicts

internal const val MAIN = "main"
private const val TENANT_LIST = "tenant-list"
private const val TENANT_JOIN = "tenant-join"
private const val SCAN = "scan"
internal const val SPACE_JOIN = "space-join"

/** 已登录，但还没有企业。只能扫码加入空间，因为只有邀请码时不知道是哪家企业的 */
@Composable
internal fun NoTenantNavigation(client: ThingLinks, opener: TargetOpener) {
    val navigation = rememberNavController()
    OpenerNavigation(opener, navigation)
    NavHost(navigation, startDestination = MAIN) {
        composable(MAIN) {
            NoTenantScreen(viewModel { NoTenantViewModel(client) }, onJoin = { navigation.open(TENANT_JOIN) }, onScan = { navigation.open(SCAN) })
        }
        composable(TENANT_JOIN) { JoinTenantScreen(viewModel { JoinTenantViewModel(client) }, onBack = navigation::back) }
        targetPages(client, navigation, opener, onType = null)
    }
}

/** 已进入企业。标签页是第一层，其余页面盖在标签页上面 */
@Composable
internal fun TenantNavigation(client: ThingLinks, tenantId: String, opener: TargetOpener) {
    val navigation = rememberNavController()
    OpenerNavigation(opener, navigation)
    val context = LocalContext.current
    val homeSpace = remember(context, tenantId) { HomeSpaceStore(context.getSharedPreferences("home", Context.MODE_PRIVATE), tenantId) }
    val access by client.access.state.collectAsStateWithLifecycle()
    val dicts = viewModel { DictStore(client.dicts::items) }
    CompositionLocalProvider(LocalDicts provides dicts) {
        ProvideAccess(access) { TenantPages(client, navigation, homeSpace, opener) }
    }
}

@Composable
private fun TenantPages(client: ThingLinks, navigation: NavHostController, homeSpace: HomeSpaceStore, opener: TargetOpener) =
    NavHost(navigation, startDestination = MAIN) {
        composable(MAIN) {
            val home = HomeRoutes(
                openDevice = navigation::openDevice,
                editFavorites = { navigation.open(favoritesRoute(it)) },
                bindDevice = { navigation.open(bindRoute(it)) },
                manageSpaces = { navigation.open(SPACE_LIST) },
                switchTenant = { navigation.open(TENANT_LIST) },
                scan = { navigation.open(SCAN) },
                createSpace = { navigation.open(SPACE_CREATE) },
                joinSpace = { navigation.open(SPACE_JOIN) },
            )
            MainScreen(viewModel { MainViewModel(client) }, TabScope(client, homeSpace, home), navigation::open, onOpenTenants = { navigation.open(TENANT_LIST) })
        }
        composable(TENANT_LIST) {
            TenantListScreen(viewModel { TenantListViewModel(client) }, onJoin = { navigation.open(TENANT_JOIN) }, onBack = navigation::back)
        }
        composable(TENANT_JOIN) { JoinTenantScreen(viewModel { JoinTenantViewModel(client) }, onBack = navigation::back) }
        // 扫码页不留在返回记录里，从加入页返回时回到扫码之前
        targetPages(client, navigation, opener, onType = { navigation.navigate(SPACE_JOIN) { popUpTo(SCAN) { inclusive = true } } })
        composable(SPACE_JOIN) {
            val joined = { id: String ->
                homeSpace.save(id)
                // 加入页不留在返回记录里，从空间详情直接回首页
                navigation.navigate(spaceRoute(id)) { popUpTo(MAIN) }
            }
            SpaceJoinScreen(viewModel { SpaceJoinViewModel(client, opener.takeInvitation()) }, joined, onBack = navigation::back)
        }
        spacePages(client, navigation, homeSpace, onScan = { navigation.open(SCAN) })
        aboutPages(navigation)
    }

/**
 * 扫码，以及打开目标之前确认企业
 *
 * @param onType 改为手动输入邀请码
 */
private fun NavGraphBuilder.targetPages(client: ThingLinks, navigation: NavController, opener: TargetOpener, onType: (() -> Unit)?) {
    composable(SCAN) {
        ScanScreen(
            onTarget = { target ->
                navigation.back()
                client.pending.offer(target)
            },
            onType = onType,
            onBack = navigation::back,
        )
    }
    composable(ENTER_TENANT) { EnterTenantPage(opener) }
}

/** 连点时只打开一次 */
internal fun NavController.open(route: String) = navigate(route) { launchSingleTop = true }

/** 连点返回时，不把第一层页面也关掉 */
internal fun NavController.back() {
    if (previousBackStackEntry != null) popBackStack()
}
