package com.mqttsnet.thinglinks.app

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.space.SpaceDetailScreen
import com.mqttsnet.thinglinks.feature.space.SpaceDetailViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceFormScreen
import com.mqttsnet.thinglinks.feature.space.SpaceFormViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceInviteScreen
import com.mqttsnet.thinglinks.feature.space.SpaceInviteViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceJoinScreen
import com.mqttsnet.thinglinks.feature.space.SpaceJoinViewModel
import com.mqttsnet.thinglinks.feature.tenant.JoinTenantScreen
import com.mqttsnet.thinglinks.feature.tenant.JoinTenantViewModel
import com.mqttsnet.thinglinks.feature.tenant.NoTenantScreen
import com.mqttsnet.thinglinks.feature.tenant.NoTenantViewModel
import com.mqttsnet.thinglinks.feature.tenant.TenantListScreen
import com.mqttsnet.thinglinks.feature.tenant.TenantListViewModel

private const val MAIN = "main"
private const val TENANT_LIST = "tenant-list"
private const val TENANT_JOIN = "tenant-join"
private const val SPACE_CREATE = "space-create"
private const val SPACE_JOIN = "space-join"

/** 已登录，但还没有企业 */
@Composable
internal fun NoTenantNavigation(client: ThingLinks) {
    val navigation = rememberNavController()
    NavHost(navigation, startDestination = MAIN) {
        composable(MAIN) { NoTenantScreen(viewModel { NoTenantViewModel(client) }, onJoin = { navigation.open(TENANT_JOIN) }) }
        composable(TENANT_JOIN) { JoinTenantScreen(viewModel { JoinTenantViewModel(client) }, onBack = navigation::back) }
    }
}

/** 已进入企业。标签页是第一层，其余页面盖在标签页上面 */
@Composable
internal fun TenantNavigation(client: ThingLinks) {
    val navigation = rememberNavController()
    val backToMain: () -> Unit = { navigation.popBackStack(MAIN, inclusive = false) }
    NavHost(navigation, startDestination = MAIN) {
        composable(MAIN) {
            MainScreen(
                client,
                viewModel { MainViewModel(client) },
                onOpenSpace = { navigation.open("space/$it") },
                onCreateSpace = { navigation.open(SPACE_CREATE) },
                onJoinSpace = { navigation.open(SPACE_JOIN) },
                onOpenTenants = { navigation.open(TENANT_LIST) },
            )
        }
        composable(TENANT_LIST) {
            TenantListScreen(viewModel { TenantListViewModel(client) }, onJoin = { navigation.open(TENANT_JOIN) }, onBack = navigation::back)
        }
        composable(TENANT_JOIN) { JoinTenantScreen(viewModel { JoinTenantViewModel(client) }, onBack = navigation::back) }
        composable(SPACE_CREATE) {
            SpaceFormScreen(viewModel { SpaceFormViewModel(client, id = null) }, onSaved = navigation::back, onClosed = backToMain, onBack = navigation::back)
        }
        composable(SPACE_JOIN) {
            SpaceJoinScreen(
                viewModel { SpaceJoinViewModel(client) },
                // 加入页不留在返回记录里，从空间详情直接回首页
                onJoined = { navigation.navigate("space/$it") { popUpTo(MAIN) } },
                onBack = navigation::back,
            )
        }
        composable("space/{id}") { entry ->
            SpaceDetailScreen(
                viewModel { SpaceDetailViewModel(client, entry.spaceId) },
                onEdit = { navigation.open("space/${entry.spaceId}/edit") },
                onInvite = { navigation.open("space/${entry.spaceId}/invite") },
                onClosed = backToMain,
                onBack = navigation::back,
            )
        }
        composable("space/{id}/edit") { entry ->
            SpaceFormScreen(viewModel { SpaceFormViewModel(client, entry.spaceId) }, onSaved = navigation::back, onClosed = backToMain, onBack = navigation::back)
        }
        composable("space/{id}/invite") { entry ->
            SpaceInviteScreen(viewModel { SpaceInviteViewModel(client, entry.spaceId) }, onClosed = backToMain, onBack = navigation::back)
        }
    }
}

private val NavBackStackEntry.spaceId get() = arguments?.getString("id").orEmpty()

/** 连点时只打开一次 */
private fun NavController.open(route: String) = navigate(route) { launchSingleTop = true }

/** 连点返回时，不把第一层页面也关掉 */
private fun NavController.back() {
    if (previousBackStackEntry != null) popBackStack()
}
