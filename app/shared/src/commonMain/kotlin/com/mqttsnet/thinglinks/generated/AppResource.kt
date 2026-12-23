// 由 scripts/generate-resources.mjs 生成，不要手改
package com.mqttsnet.thinglinks.generated

/** 平台给“物联网移动端”登记的菜单和按钮 */
public enum class AppResource(public val code: String) {
    /** 首页 */
    HOME("mobile:home"),
    /** 设备 */
    DEVICE("mobile:device"),
    /** 控制设备 */
    DEVICE_CONTROL("mobile:device:control"),
    /** 历史曲线 */
    DEVICE_HISTORY("mobile:device:history"),
    /** 命令记录 */
    DEVICE_COMMAND("mobile:device:command"),
    /** 自定义面板 */
    DEVICE_PANEL("mobile:device:panel"),
    /** 固件升级 */
    DEVICE_OTA("mobile:device:ota"),
    /** 空间 */
    SPACE("mobile:space"),
    /** 创建空间 */
    SPACE_ADD("mobile:space:add"),
    /** 管理空间和房间 */
    SPACE_EDIT("mobile:space:edit"),
    /** 添加设备（绑定码） */
    SPACE_CLAIM("mobile:space:claim"),
    /** 绑定企业设备 */
    SPACE_BIND("mobile:space:bind"),
    /** 移除设备 */
    SPACE_UNBIND("mobile:space:unbind"),
    /** 邀请和管理成员 */
    SPACE_MEMBER("mobile:space:member"),
    /** 告警 */
    ALARM("mobile:alarm"),
    /** 处理告警 */
    ALARM_HANDLE("mobile:alarm:handle"),
    /** 自动化 */
    AUTOMATION("mobile:automation"),
    /** 执行场景 */
    AUTOMATION_RUN("mobile:automation:run"),
    /** 新建和修改 */
    AUTOMATION_EDIT("mobile:automation:edit"),
    /** 视频 */
    VIDEO("mobile:video"),
    /** 云台和对讲 */
    VIDEO_CONTROL("mobile:video:control"),
    /** 小联 */
    ASSISTANT("mobile:assistant"),
    /** 语音和视频通话 */
    ASSISTANT_CALL("mobile:assistant:call"),
    /** 让小联控制设备 */
    ASSISTANT_CONTROL("mobile:assistant:control"),
    /** 我的 */
    MINE("mobile:mine"),
}
