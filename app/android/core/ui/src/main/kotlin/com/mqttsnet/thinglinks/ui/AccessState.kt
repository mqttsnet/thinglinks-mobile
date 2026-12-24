package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.AccessState
import com.mqttsnet.thinglinks.feature.menu.Menus
import com.mqttsnet.thinglinks.generated.AppResource

/** 当前企业里的权限。按钮用 [Guarded]，只有要决定整块内容显示不显示时才直接用它 */
val LocalAccess = compositionLocalOf { Access(emptySet()) }

/** 平台配置的菜单，已经去掉没有权限的 */
val LocalMenus = compositionLocalOf { Menus(emptyList(), emptyList()) }

/** 还没取到权限时按没有权限处理，入口先不显示 */
val AccessState.access: Access get() = (this as? AccessState.Ready)?.access ?: Access(emptySet())

/** 有没有首页。没有时，“在首页显示”和“常用设备”没有意义 */
val Menus.hasHome: Boolean get() = tabs.any { it.resource == AppResource.HOME }

/** 由进入企业后的根页面调用一次，下面的页面都从 [LocalAccess] 和 [LocalMenus] 取 */
@Composable
fun ProvideAccess(state: AccessState, content: @Composable () -> Unit) {
    val menus = (state as? AccessState.Ready)?.menus ?: Menus(emptyList(), emptyList())
    CompositionLocalProvider(LocalAccess provides state.access, LocalMenus provides menus, content = content)
}
