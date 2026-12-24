package com.mqttsnet.thinglinks.platform.permission

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 各版本系统的权限名称不一样，状态的判断也不一样 */
class PermissionRuleTest {
    private fun prompted(permission: SystemPermission, api: Int) = requirementOf(permission, api).prompted.map { it.substringAfterLast('.') }

    private fun declared(permission: SystemPermission, api: Int) = requirementOf(permission, api).declared.map { it.substringAfterLast('.') }

    private fun status(permission: SystemPermission, api: Int, granted: Set<String>, refused: Boolean = false, canAskAgain: Boolean = false) =
        statusOf(requirementOf(permission, api), { it.substringAfterLast('.') in granted }, refused, canAskAgain)

    @Test
    fun namesFollowSystemVersion() {
        assertEquals(listOf("CAMERA"), prompted(SystemPermission.Camera, 26))
        assertEquals(listOf("READ_EXTERNAL_STORAGE"), prompted(SystemPermission.Photos, 32))
        assertEquals(listOf("READ_MEDIA_IMAGES"), prompted(SystemPermission.Photos, 33))
        assertEquals(listOf("READ_MEDIA_IMAGES", "READ_MEDIA_VISUAL_USER_SELECTED"), prompted(SystemPermission.Photos, 34))
        assertEquals(emptyList(), prompted(SystemPermission.Bluetooth, 30))
        assertEquals(listOf("BLUETOOTH", "BLUETOOTH_ADMIN"), declared(SystemPermission.Bluetooth, 30))
        assertEquals(listOf("BLUETOOTH_SCAN", "BLUETOOTH_CONNECT"), prompted(SystemPermission.Bluetooth, 31))
        assertEquals(emptyList(), prompted(SystemPermission.Notifications, 32))
        assertEquals(listOf("POST_NOTIFICATIONS"), declared(SystemPermission.Notifications, 32))
        assertEquals(listOf("POST_NOTIFICATIONS"), prompted(SystemPermission.Notifications, 33))
    }

    @Test
    fun nothingToPromptIsGranted() = assertEquals(PermissionStatus.Granted, status(SystemPermission.Bluetooth, 30, emptySet()))

    @Test
    fun partial() {
        assertEquals(PermissionStatus.Limited, status(SystemPermission.Photos, 34, setOf("READ_MEDIA_VISUAL_USER_SELECTED")))
        assertEquals(PermissionStatus.Granted, status(SystemPermission.Photos, 34, setOf("READ_MEDIA_IMAGES", "READ_MEDIA_VISUAL_USER_SELECTED")))
        assertEquals(PermissionStatus.Limited, status(SystemPermission.Location, 36, setOf("ACCESS_COARSE_LOCATION")))
        assertEquals(PermissionStatus.Denied, status(SystemPermission.Location, 36, emptySet()))
    }

    @Test
    fun deniedOrBlocked() {
        assertEquals(PermissionStatus.Denied, status(SystemPermission.Camera, 36, emptySet()), "从没问过")
        assertEquals(PermissionStatus.Denied, status(SystemPermission.Camera, 36, emptySet(), refused = true, canAskAgain = true), "拒绝过一次")
        assertEquals(PermissionStatus.Blocked, status(SystemPermission.Camera, 36, emptySet(), refused = true), "不再询问")
        assertEquals(PermissionStatus.Granted, status(SystemPermission.Camera, 36, setOf("CAMERA"), refused = true), "在设置里打开了")
        assertTrue(PermissionStatus.Granted.usable && PermissionStatus.Limited.usable && !PermissionStatus.Denied.usable && !PermissionStatus.Blocked.usable && !PermissionStatus.Unsupported.usable)
    }
}
