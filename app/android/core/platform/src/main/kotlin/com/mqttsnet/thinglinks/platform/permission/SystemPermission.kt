package com.mqttsnet.thinglinks.platform.permission

/**
 * 需要用户同意的系统权限。
 *
 * 清单里只声明已经用到的，没有用到就声明会被应用商店拒审。用到时在对应业务模块的 AndroidManifest.xml 里补上，
 * 要补哪几行见 [requirementOf]。没有声明的返回 [PermissionStatus.Unsupported]，不会崩溃。
 */
enum class SystemPermission { Camera, Photos, Location, Microphone, Bluetooth, Notifications }

enum class PermissionStatus {
    Granted,

    /** 只给了一部分，例如只选了几张照片、只给了大致位置 */
    Limited,

    /** 还可以再弹窗问 */
    Denied,

    /** 系统不再弹窗，只能去设置里打开 */
    Blocked,

    /** 清单里没有声明，或者设备没有这个硬件 */
    Unsupported,

    ;

    val usable: Boolean get() = this == Granted || this == Limited
}
