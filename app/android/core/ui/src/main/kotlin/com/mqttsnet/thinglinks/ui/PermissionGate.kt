package com.mqttsnet.thinglinks.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.platform.permission.PermissionManager
import com.mqttsnet.thinglinks.platform.permission.PermissionStatus
import com.mqttsnet.thinglinks.platform.permission.SystemPermission
import com.mqttsnet.thinglinks.strings.R

/**
 * 有权限才显示 [content]。进入页面时申请一次，被拒绝后说明原因并给出“去设置”，从设置返回会重新检查。
 *
 * @param message 说明要这项权限做什么
 * @param unsupported 清单里没有声明，或者设备没有这个硬件
 * @param alternative 没有权限时的其他办法，放在“去设置”下面
 */
@Composable
fun PermissionGate(
    permission: SystemPermission,
    title: String,
    message: String,
    @DrawableRes icon: Int,
    unsupported: @Composable () -> Unit,
    alternative: @Composable ColumnScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    val activity = LocalActivity.current as ComponentActivity
    val manager = remember(activity) { PermissionManager(activity) }
    var status by remember(manager, permission) { mutableStateOf(manager.status(permission)) }
    // 旋转屏幕后不重复申请
    var asked by rememberSaveable(permission) { mutableStateOf(false) }
    var asking by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { status = manager.status(permission) }
    LaunchedEffect(manager, permission) {
        if (asked || status.usable || status == PermissionStatus.Unsupported) return@LaunchedEffect
        asked = true
        asking = true
        status = manager.request(permission)
        asking = false
    }
    when {
        status.usable -> content()
        status == PermissionStatus.Unsupported -> unsupported()
        asked && !asking -> PermissionDenied(title, message, icon, manager::openSettings, alternative)
    }
}

@Composable
private fun PermissionDenied(title: String, message: String, @DrawableRes icon: Int, onSettings: () -> Unit, alternative: @Composable ColumnScope.() -> Unit) =
    TipCard(message, title = title, icon = icon, warn = true) {
        TLButton(stringResource(R.string.common_settings), onSettings, Modifier.fillMaxWidth())
        alternative()
    }

@Preview
@Composable
private fun PermissionDeniedPreview() = TLTheme {
    PermissionDenied("没有相机权限", "允许使用相机后才能扫码，也可以手动输入邀请码", TLIcons.Camera, {}) {
        TLButton("输入邀请码", {}, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
    }
}

@Preview
@Composable
private fun PermissionDeniedDarkPreview() = TLTheme(dark = true) { PermissionDenied("没有相机权限", "允许使用相机后才能扫码", TLIcons.Camera, {}) {} }
