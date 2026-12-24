package com.mqttsnet.thinglinks.feature.menu

import com.mqttsnet.thinglinks.generated.AppResource
import kotlinx.serialization.Serializable

/** 菜单放在哪里。在 contracts/app-resources.json 里登记 */
public enum class MenuPlace {
    /** 标签栏 */
    TAB,

    /** “我的”里的一行 */
    ENTRY,
}

/**
 * 平台“应用资源”里配置的一个菜单。
 *
 * @property resource App 自带的页面，界面按它找到要打开哪个；为 null 时打开 [link]
 * @property title 管理员改过的名称；没有改过时为 null，用 App 自带的翻译
 * @property icon 配置的图标名称；没有配置或者 App 没有这个图标时，用自带的
 * @property link 网页地址，只会是 https
 */
public data class Menu(val code: String, val resource: AppResource?, val title: String? = null, val icon: String? = null, val link: String? = null)

/**
 * 当前用户能看到的菜单，顺序由平台决定。
 *
 * @property tabs 标签栏，从左到右。“我的”始终在最后，不在这里：切换企业和退出登录都在那里，不受权限限制
 * @property entries “我的”里的入口
 */
public data class Menus(val tabs: List<Menu>, val entries: List<Menu>)

/** 平台返回的菜单，字段名与服务端一致 */
@Serializable
internal data class Router(
    val code: String? = null,
    val name: String? = null,
    val openWith: String? = null,
    val link: String? = null,
    val meta: Meta? = null,
    val children: List<Router>? = null,
) {
    @Serializable
    internal data class Meta(val title: String? = null, val icon: String? = null, val hideMenu: Boolean? = null)
}

private val WEB = setOf("02", "03")

/**
 * 规则由 contracts/cases/menus.json 约束。
 *
 * @param routers 平台的菜单配置，没有取到时为 null，这时用自带的顺序
 * @param codes 有权限的资源编码
 */
internal fun menusOf(routers: List<Router>?, codes: Set<String>): Menus {
    val menus = if (routers == null) {
        AppResource.entries.filter { it.place != null && it.code in codes }.map { Menu(it.code, it) }
    } else {
        routers.flatMap(Router::visible).mapNotNull { it.toMenu(codes) }.distinctBy { it.code }
    }
    return Menus(menus.filter { it.resource?.place == MenuPlace.TAB }, menus.filter { it.resource?.place != MenuPlace.TAB })
}

/** 隐藏的菜单连同下级一起去掉，其余按显示顺序排成一列 */
private fun Router.visible(): List<Router> = if (meta?.hideMenu == true) emptyList() else listOf(this) + children.orEmpty().flatMap(Router::visible)

private fun Router.toMenu(codes: Set<String>): Menu? {
    val code = code ?: return null
    val title = (meta?.title ?: name)?.ifBlank { null }
    val icon = meta?.icon?.ifBlank { null }
    val resource = AppResource.entries.find { it.code == code }
    return when {
        resource != null -> Menu(code, resource, title.takeIf { it != resource.title }, icon).takeIf { resource.place != null && code in codes }
        openWith in WEB && link?.startsWith("https://") == true && title != null -> Menu(code, null, title, icon, link)
        // 可能来自更新的版本，这个版本打不开
        else -> null
    }
}
