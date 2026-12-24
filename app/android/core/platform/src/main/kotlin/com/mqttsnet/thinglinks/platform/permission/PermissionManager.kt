package com.mqttsnet.thinglinks.platform.permission

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.mqttsnet.thinglinks.core.log.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import kotlin.coroutines.resume

/** 系统权限的唯一入口，只在主线程使用。页面里优先用 `PermissionGate` */
class PermissionManager(private val activity: ComponentActivity) {
    /**
     * 有没有被拒绝过。系统在“从没问过”和“不再询问”时返回的结果一样，只能自己记。
     * 点弹窗外面关掉的不算拒绝，下次还能再问
     */
    private val refusals = activity.applicationContext.getSharedPreferences("permission", Context.MODE_PRIVATE)

    fun status(permission: SystemPermission): PermissionStatus {
        val requirement = requirementOf(permission, Build.VERSION.SDK_INT)
        if (!supported(permission, requirement)) return PermissionStatus.Unsupported
        if (permission == SystemPermission.Notifications && requirement.prompted.isEmpty()) return legacyNotifications()
        val canAskAgain = requirement.prompted.any(activity::shouldShowRequestPermissionRationale)
        val status = statusOf(requirement, ::granted, refusals.getBoolean(permission.name, false), canAskAgain)
        when {
            canAskAgain -> refusals.edit().putBoolean(permission.name, true).apply()
            // 以后在设置里改成“每次都询问”时，系统会重新弹窗
            status.usable -> refusals.edit().remove(permission.name).apply()
        }
        return status
    }

    /** 弹出系统的申请窗口，等用户选完。已经有权限或没有声明时直接返回 */
    suspend fun request(permission: SystemPermission): PermissionStatus {
        val current = status(permission)
        val names = requirementOf(permission, Build.VERSION.SDK_INT).prompted
        if (current.usable || current == PermissionStatus.Unsupported || names.isEmpty()) return current
        var launcher: ActivityResultLauncher<Array<String>>? = null
        try {
            suspendCancellableCoroutine { continuation ->
                // 每次用新的名称，同时申请两次也不会互相覆盖
                launcher = activity.activityResultRegistry.register("permission-${UUID.randomUUID()}", ActivityResultContracts.RequestMultiplePermissions()) {
                    if (continuation.isActive) continuation.resume(Unit)
                }.also { it.launch(names.toTypedArray()) }
            }
        } finally {
            launcher?.unregister()
        }
        return status(permission)
    }

    /** 打开系统设置里本应用的页面 */
    fun openSettings() = activity.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", activity.packageName, null)))

    private fun supported(permission: SystemPermission, requirement: PermissionRequirement): Boolean {
        val manager = activity.packageManager
        val declared = manager.getPackageInfo(activity.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        val missing = requirement.declared - declared.toSet()
        if (missing.isNotEmpty()) Log.warn("permission", "清单里没有声明 $permission 需要的权限：${missing.joinToString()}")
        return missing.isEmpty() && requirement.feature?.let(manager::hasSystemFeature) != false
    }

    /** 没有弹窗的系统版本，用户仍然可以在设置里关掉通知 */
    private fun legacyNotifications() =
        if (activity.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) PermissionStatus.Granted else PermissionStatus.Blocked

    private fun granted(name: String) = activity.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED
}
