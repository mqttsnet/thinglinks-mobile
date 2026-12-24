package com.mqttsnet.thinglinks.app

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.feature.alarm.AlarmListScreen
import com.mqttsnet.thinglinks.feature.device.DeviceListScreen
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.feature.home.HomeScreen
import com.mqttsnet.thinglinks.feature.home.HomeViewModel
import com.mqttsnet.thinglinks.feature.menu.Menu
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.HomeSpaceStore
import com.mqttsnet.thinglinks.ui.LocalMenus

/** 平台登记的菜单打开哪个页面。新增页面只在这里加一行，标签栏和“我的”都由菜单生成 */
internal val MenuPages: Map<AppResource, MenuPage> = mapOf(
    AppResource.HOME to MenuPage.Tab(R.string.tab_home, TLIcons.Home) { title -> HomeScreen(title, viewModel { HomeViewModel(client, homeSpace) }, home) },
    AppResource.DEVICE to MenuPage.Tab(R.string.tab_device, TLIcons.Devices) { title -> DeviceListScreen(title) },
    AppResource.ALARM to MenuPage.Tab(R.string.tab_alarm, TLIcons.Bell) { title -> AlarmListScreen(title) },
    AppResource.SPACE to MenuPage.Entry(R.string.me_spaces, TLIcons.Layers, SPACE_LIST),
)

/** 标签里的页面要用到的 */
internal class TabScope(val client: ThingLinks, val homeSpace: HomeSpaceStore, val home: HomeRoutes)

/** 名称和图标在管理员没有改过时使用 */
internal sealed interface MenuPage {
    @get:StringRes
    val title: Int

    @get:DrawableRes
    val icon: Int

    class Tab(override val title: Int, override val icon: Int, val content: @Composable TabScope.(title: String) -> Unit) : MenuPage

    /** “我的”里的入口，打开导航里的 [route] */
    class Entry(override val title: Int, override val icon: Int, val route: String) : MenuPage
}

/** 管理员改过的名称优先 */
@Composable
internal fun Menu.titleOn(page: MenuPage?): String = title ?: page?.let { stringResource(it.title) } ?: code

/** 从入口打开的第一个页面，标题和入口的名称一样 */
@Composable
internal fun menuTitle(resource: AppResource): String {
    val menu = LocalMenus.current.run { tabs + entries }.find { it.resource == resource } ?: Menu(resource.code, resource)
    return menu.titleOn(MenuPages[resource])
}

/** 平台上可以填任意图标名称，App 没有的用自带的 */
@DrawableRes
internal fun Menu.iconOn(page: MenuPage?): Int = icon?.let(TLIcons.byName::get) ?: page?.icon ?: TLIcons.Link
