package com.mqttsnet.thinglinks.platform.permission

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build.VERSION_CODES

/**
 * 某个系统版本上，一项权限要满足什么
 *
 * @property declared 清单里必须都有
 * @property prompted 要弹窗申请的。为空表示这个版本没有弹窗，声明了就能用
 * @property partial 只给了其中任意一个时，算只给了一部分
 * @property feature 设备要有的硬件
 */
internal data class PermissionRequirement(
    val declared: List<String>,
    val prompted: List<String> = declared,
    val partial: List<String> = emptyList(),
    val feature: String? = null,
)

/** 同一项权限在不同系统版本上名称不同，新增权限只改这里 */
// 权限名只是文字，已经按 api 选，旧系统不会用到新的
@SuppressLint("InlinedApi")
internal fun requirementOf(permission: SystemPermission, api: Int): PermissionRequirement = when (permission) {
    SystemPermission.Camera -> PermissionRequirement(listOf(Manifest.permission.CAMERA), feature = PackageManager.FEATURE_CAMERA_ANY)
    // 只是选几张图片时用系统的照片选择器，不需要任何权限
    SystemPermission.Photos -> when {
        api >= VERSION_CODES.UPSIDE_DOWN_CAKE -> PermissionRequirement(
            listOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED),
            partial = listOf(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED),
        )
        api >= VERSION_CODES.TIRAMISU -> PermissionRequirement(listOf(Manifest.permission.READ_MEDIA_IMAGES))
        else -> PermissionRequirement(listOf(Manifest.permission.READ_EXTERNAL_STORAGE))
    }
    SystemPermission.Location -> PermissionRequirement(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
        partial = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
    )
    SystemPermission.Microphone -> PermissionRequirement(listOf(Manifest.permission.RECORD_AUDIO), feature = PackageManager.FEATURE_MICROPHONE)
    // 安卓 11 及以前连接蓝牙不用弹窗，但扫描附近设备还要另外申请定位
    SystemPermission.Bluetooth ->
        if (api >= VERSION_CODES.S) {
            PermissionRequirement(listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT), feature = PackageManager.FEATURE_BLUETOOTH_LE)
        } else {
            PermissionRequirement(
                listOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN),
                prompted = emptyList(),
                feature = PackageManager.FEATURE_BLUETOOTH_LE,
            )
        }
    // 安卓 12 及以前没有弹窗，默认允许，用户可以在设置里关掉
    SystemPermission.Notifications -> PermissionRequirement(
        listOf(Manifest.permission.POST_NOTIFICATIONS),
        prompted = if (api >= VERSION_CODES.TIRAMISU) listOf(Manifest.permission.POST_NOTIFICATIONS) else emptyList(),
    )
}

/**
 * @param refused 用户拒绝过，见 [PermissionManager]
 * @param canAskAgain 系统是否建议再解释一次，只有拒绝过又没有选“不再询问”时才为 true
 */
internal fun statusOf(requirement: PermissionRequirement, granted: (String) -> Boolean, refused: Boolean, canAskAgain: Boolean): PermissionStatus = when {
    requirement.prompted.all(granted) -> PermissionStatus.Granted
    requirement.partial.any(granted) -> PermissionStatus.Limited
    refused && !canAskAgain -> PermissionStatus.Blocked
    else -> PermissionStatus.Denied
}
