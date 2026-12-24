// 由 scripts/generate-resources.mjs 生成，不要手改
package com.mqttsnet.thinglinks.generated

import com.mqttsnet.thinglinks.feature.menu.MenuPlace

/** 平台给“物联网移动端”登记的菜单和按钮。[title] 是登记时的名称，[place] 是菜单放在哪里，按钮没有 */
public enum class AppResource(public val code: String, internal val title: String, internal val place: MenuPlace? = null) {
    HOME("mobile:home", "首页", MenuPlace.TAB),
    DEVICE("mobile:device", "设备", MenuPlace.TAB),
    DEVICE_CONTROL("mobile:device:control", "控制设备"),
    DEVICE_HISTORY("mobile:device:history", "历史曲线"),
    DEVICE_COMMAND("mobile:device:command", "命令记录"),
    DEVICE_PANEL("mobile:device:panel", "自定义面板"),
    SPACE("mobile:space", "空间", MenuPlace.ENTRY),
    SPACE_ADD("mobile:space:add", "创建空间"),
    SPACE_EDIT("mobile:space:edit", "管理空间和房间"),
    SPACE_CLAIM("mobile:space:claim", "添加设备（绑定码）"),
    SPACE_BIND("mobile:space:bind", "绑定企业设备"),
    SPACE_UNBIND("mobile:space:unbind", "移除设备"),
    SPACE_MEMBER("mobile:space:member", "邀请和管理成员"),
    ALARM("mobile:alarm", "告警", MenuPlace.TAB),
    ALARM_HANDLE("mobile:alarm:handle", "处理告警"),
}

/** “物联网移动端”在平台里的编号，由平台的初始数据固定 */
internal const val APPLICATION_ID = "524352044412200328"
