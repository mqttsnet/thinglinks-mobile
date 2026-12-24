package com.mqttsnet.thinglinks.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.home.components.AddMenu
import com.mqttsnet.thinglinks.feature.home.components.FavoriteSection
import com.mqttsnet.thinglinks.feature.home.components.NoSpaceGuide
import com.mqttsnet.thinglinks.feature.home.components.OverviewCard
import com.mqttsnet.thinglinks.feature.home.components.SpaceMenu
import com.mqttsnet.thinglinks.feature.space.SpaceDetail
import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.TipCard
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.guarded
import com.mqttsnet.thinglinks.ui.R as UiR

/** 从首页能打开的页面。空间编号作为第一个参数 */
class HomeRoutes(
    val openDevice: (space: String, device: String) -> Unit,
    val editFavorites: (space: String) -> Unit,
    val bindDevice: (space: String) -> Unit,
    val manageSpaces: () -> Unit,
    val switchTenant: () -> Unit,
    val scan: () -> Unit,
    val createSpace: () -> Unit,
    val joinSpace: () -> Unit,
)

@Composable
fun HomeScreen(title: String, model: HomeViewModel, routes: HomeRoutes) {
    val state by model.spaces.state.collectAsStateWithLifecycle()
    val content by model.content.collectAsStateWithLifecycle()
    val accessState by model.access.collectAsStateWithLifecycle()
    val access = accessState.access
    val toast = rememberToastState()
    // 创建、加入、退出空间，或者改了设备后回到这里，也靠它刷新
    ReloadEffect(load = model.spaces::load)
    val spaces = (state as? LoadState.Loaded)?.value
    ScreenScaffold(
        title = { SpaceMenu(title, spaces, access.has(AppResource.SPACE), model::select, routes) },
        toast = toast,
        actions = { AddMenu(access.has(AppResource.SPACE_ADD), routes) },
    ) {
        LoadStateContent(state, model.spaces::load) { home ->
            val current = content
            if (home.current == null || current == null) {
                NoSpaceGuide(access.has(AppResource.SPACE_ADD), routes)
            } else {
                // 换空间时整个重建，否则会先画一帧上一个空间的设备
                key(current) { HomeContentView(current, access, toast, onRetry = model.spaces::load, routes) }
            }
        }
    }
}

/** @param onRetry 概览加载失败时连同空间列表一起重试，空间已经没了就会换成另一个 */
@Composable
private fun HomeContentView(content: HomeContent, access: Access, toast: TLToastState, onRetry: () -> Unit, routes: HomeRoutes) {
    val detail by content.detail.state.collectAsStateWithLifecycle()
    LoadStateContent(detail, onRetry, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { space ->
        if (space.devices.isEmpty()) NoDeviceCard(space, access, toast, routes) else OverviewCard(DeviceCounts.of(space.devices))
    }
    val empty = (detail as? LoadState.Loaded)?.value?.devices?.isEmpty() == true
    if (!empty && access.has(AppResource.HOME)) {
        val favorites by content.favorites.state.collectAsStateWithLifecycle()
        FavoriteSection(favorites, content.favorites::load, onEdit = { routes.editFavorites(content.id) }, onOpen = { routes.openDevice(content.id, it) })
    }
}

@Composable
private fun NoDeviceCard(space: SpaceDetail, access: Access, toast: TLToastState, routes: HomeRoutes) {
    val bind = access.check(SpaceAction.BIND_DEVICE, space.role)
    TipCard(stringResource(R.string.home_device_empty), icon = TLIcons.Chip) {
        if (bind != Permission.HIDDEN) TLButton(stringResource(UiR.string.space_bind_title), guarded(bind, toast) { routes.bindDevice(space.id) })
    }
}

@Preview
@Composable
private fun HomePreview() = TLTheme {
    val space = SpaceSummary("11", "示范园")
    val routes = HomeRoutes({ _, _ -> }, {}, {}, {}, {}, {}, {}, {})
    ScreenScaffold({ SpaceMenu("首页", HomeSpaces(listOf(space), space), canManage = true, {}, routes) }, actions = { AddMenu(canCreate = true, routes) }) {
        OverviewCard(DeviceCounts(total = 3, online = 2, offline = 1, unconnected = 0))
        FavoriteSection(LoadState.Loaded(listOf(SpaceDevice("d1", "一号温室温湿度"), SpaceDevice("d2", "水泵"))), {}, {}, {})
        NoDeviceCard(SpaceDetail("11", "示范园"), Access(emptySet()), rememberToastState(), routes)
    }
}
