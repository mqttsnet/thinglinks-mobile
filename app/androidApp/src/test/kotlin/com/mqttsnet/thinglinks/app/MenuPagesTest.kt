package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.menu.Menu
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.testing.ServerTest
import com.mqttsnet.thinglinks.ui.access
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MenuPagesTest : ServerTest() {
    /** 平台能配置的菜单，这个版本都要有页面，否则点了没有反应 */
    @Test
    fun everyMenuHasAPage() = test {
        resources(*AppResource.entries.map { it.code }.toTypedArray())
        replies["GET /oauth/anyone/visible/resource"] = failure(500, "取不到配置")
        val client = client()
        client.access.load()
        val menus = assertIs<AccessState.Ready>(client.access.state.value).menus
        menus.tabs.forEach { assertIs<MenuPage.Tab>(MenuPages[it.resource], it.code) }
        menus.entries.forEach { assertIs<MenuPage.Entry>(MenuPages[it.resource], it.code) }
        assertEquals(MenuPages.keys, (menus.tabs + menus.entries).mapNotNull { it.resource }.toSet(), "没有登记的菜单不用写页面")
    }

    @Test
    fun usesConfiguredIconsWhenKnown() {
        val page = MenuPages[AppResource.HOME]
        fun icon(name: String?) = Menu("mobile:home", AppResource.HOME, icon = name).iconOn(page)
        assertEquals(TLIcons.Building, icon("building"))
        assertEquals(TLIcons.Home, icon(null))
        assertEquals(TLIcons.Home, icon("ant-design:home"), "PC 的图标名称，App 没有")
        assertEquals(TLIcons.Link, Menu("help", null, "帮助", link = "https://example.com").iconOn(null))
    }
}
