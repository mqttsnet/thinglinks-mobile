package com.mqttsnet.thinglinks.app

import android.net.Uri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.home.FavoriteEditScreen
import com.mqttsnet.thinglinks.feature.home.FavoriteEditViewModel
import com.mqttsnet.thinglinks.feature.space.BindDeviceScreen
import com.mqttsnet.thinglinks.feature.space.BindDeviceViewModel
import com.mqttsnet.thinglinks.feature.space.RoomManageScreen
import com.mqttsnet.thinglinks.feature.space.RoomManageViewModel
import com.mqttsnet.thinglinks.feature.space.RoomScreen
import com.mqttsnet.thinglinks.feature.space.RoomViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceDetailRoutes
import com.mqttsnet.thinglinks.feature.space.SpaceDetailScreen
import com.mqttsnet.thinglinks.feature.space.SpaceDetailViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceDeviceFormScreen
import com.mqttsnet.thinglinks.feature.space.SpaceDeviceFormViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceDeviceScreen
import com.mqttsnet.thinglinks.feature.space.SpaceDeviceViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceFormScreen
import com.mqttsnet.thinglinks.feature.space.SpaceFormViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceInviteScreen
import com.mqttsnet.thinglinks.feature.space.SpaceInviteViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceListScreen
import com.mqttsnet.thinglinks.feature.space.SpaceListViewModel
import com.mqttsnet.thinglinks.feature.space.SpaceMembersScreen
import com.mqttsnet.thinglinks.feature.space.SpaceMembersViewModel
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.HomeSpaceStore

internal const val SPACE_LIST = "spaces"
internal const val SPACE_CREATE = "space-create"

/** 某个空间的页面都以它开头 */
private const val SPACE_PREFIX = "space/"

internal fun spaceRoute(id: String) = "space/$id"
internal fun favoritesRoute(space: String) = "space/$space/favorites"
internal fun bindRoute(space: String) = "space/$space/bind"

/** 空间和空间里的设备 */
internal fun NavGraphBuilder.spacePages(client: ThingLinks, navigation: NavController, homeSpace: HomeSpaceStore, onScan: () -> Unit) {
    val back = navigation::back
    // 空间没了，它的页面全部关掉，回到打开它之前的页面
    val close: () -> Unit = {
        while (navigation.currentDestination?.route?.startsWith(SPACE_PREFIX) == true) navigation.popBackStack()
    }

    // 新建的空间接着就要用，首页切换过去
    val created = { id: String ->
        homeSpace.save(id)
        back()
    }

    composable(SPACE_LIST) {
        SpaceListScreen(
            menuTitle(AppResource.SPACE),
            viewModel { SpaceListViewModel(client, homeSpace) },
            onOpen = { navigation.open(spaceRoute(it)) },
            onScan = onScan,
            onCreate = { navigation.open(SPACE_CREATE) },
            onBack = back,
        )
    }
    composable(SPACE_CREATE) { SpaceFormScreen(viewModel { SpaceFormViewModel(client, id = null) }, onSaved = created, onClosed = close, onBack = back) }
    composable("space/{id}") { entry ->
        val id = entry.spaceId
        SpaceDetailScreen(
            viewModel { SpaceDetailViewModel(client, homeSpace, id) },
            SpaceDetailRoutes(
                edit = { navigation.open("space/$id/edit") },
                members = { navigation.open("space/$id/members") },
                invite = { navigation.open("space/$id/invite") },
                room = { navigation.open("space/$id/rooms/$it") },
                manageRooms = { navigation.open("space/$id/rooms") },
                device = { navigation.openDevice(id, it) },
                bindDevice = { navigation.open(bindRoute(id)) },
            ),
            onClosed = close,
            onBack = back,
        )
    }
    composable("space/{id}/edit") { entry ->
        SpaceFormScreen(viewModel { SpaceFormViewModel(client, entry.spaceId) }, onSaved = { back() }, onClosed = close, onBack = back)
    }
    composable("space/{id}/members") { entry ->
        val invite = { navigation.open("space/${entry.spaceId}/invite") }
        SpaceMembersScreen(viewModel { SpaceMembersViewModel(client, entry.spaceId) }, onInvite = invite, onClosed = close, onBack = back)
    }
    composable("space/{id}/invite") { entry -> SpaceInviteScreen(viewModel { SpaceInviteViewModel(client, entry.spaceId) }, onClosed = close, onBack = back) }
    composable("space/{id}/rooms") { entry -> RoomManageScreen(viewModel { RoomManageViewModel(client, entry.spaceId) }, onClosed = close, onBack = back) }
    composable("space/{id}/rooms/{room}") { entry ->
        val model = viewModel { RoomViewModel(client, entry.spaceId, entry.arguments?.getString("room").orEmpty()) }
        RoomScreen(model, onOpenDevice = { navigation.openDevice(entry.spaceId, it) }, onClosed = close, onBack = back)
    }
    composable("space/{id}/favorites") { entry -> FavoriteEditScreen(viewModel { FavoriteEditViewModel(client, entry.spaceId) }, onSaved = back, onClosed = close, onBack = back) }
    composable("space/{id}/bind") { entry -> BindDeviceScreen(viewModel { BindDeviceViewModel(client, entry.spaceId) }, onClosed = close, onBack = back) }
    composable("space/{id}/devices/{device}") { entry ->
        SpaceDeviceScreen(
            viewModel { SpaceDeviceViewModel(client, entry.spaceId, entry.device.orEmpty()) },
            onEdit = { navigation.open("${deviceRoute(entry.spaceId, entry.device.orEmpty())}/edit") },
            onOpenDevice = { navigation.openDevice(entry.spaceId, it) },
            onClosed = close,
            onBack = back,
        )
    }
    composable("space/{id}/devices/{device}/edit") { entry ->
        SpaceDeviceFormScreen(viewModel { SpaceDeviceFormViewModel(client, entry.spaceId, entry.device.orEmpty()) }, onSaved = back, onClosed = close, onBack = back)
    }
}

/** 设备标识由厂商决定，可能带有斜杠等字符 */
private fun deviceRoute(space: String, device: String) = "space/$space/devices/${Uri.encode(device)}"

/** 从网关进子设备时还是同一种页面，不能用 [open]，那样会替换掉网关。连点时只打开一次 */
internal fun NavController.openDevice(space: String, device: String) {
    if (currentBackStackEntry?.device != device) navigate(deviceRoute(space, device))
}

private val NavBackStackEntry.spaceId get() = arguments?.getString("id").orEmpty()
private val NavBackStackEntry.device get() = arguments?.getString("device")
