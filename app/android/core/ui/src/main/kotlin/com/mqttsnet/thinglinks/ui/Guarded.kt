package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R

/** 只看资源权限：没有就不显示 */
@Composable
fun Guarded(resource: AppResource, content: @Composable () -> Unit) {
    if (LocalAccess.current.has(resource)) content()
}

/**
 * 还要看空间身份：没有资源权限时不显示；身份不够时仍然显示，点了只说明原因
 *
 * @param role 我在这个空间里的身份
 * @param content `reason` 是不能操作的原因，交给 [LockIcon] 显示小锁；可以操作时为 null。点击时调用 `onClick`
 */
@Composable
fun Guarded(action: SpaceAction, role: SpaceRole, onClick: () -> Unit, content: @Composable (reason: String?, onClick: () -> Unit) -> Unit) =
    Guarded(LocalAccess.current.check(action, role), onClick, content)

/** 权限已经在别处算好时用，例如对某个成员的操作 */
@Composable
fun Guarded(permission: Permission, onClick: () -> Unit, content: @Composable (reason: String?, onClick: () -> Unit) -> Unit) {
    val toast = LocalToast.current
    when (val reason = permission.reason()) {
        null -> if (permission != Permission.HIDDEN) content(null, onClick)
        else -> content(reason) { toast?.show(reason) }
    }
}

/** 空间身份不够时的说明，其他情况没有 */
@Composable
private fun Permission.reason(): String? = when (this) {
    Permission.NEEDS_ADMIN -> stringResource(R.string.space_permission_needs_admin)
    Permission.NEEDS_OWNER -> stringResource(R.string.space_permission_needs_owner)
    Permission.GRANTED, Permission.HIDDEN -> null
}

@Composable
private fun Samples(role: SpaceRole) = CompositionLocalProvider(LocalAccess provides Access(setOf(AppResource.SPACE_EDIT.code))) {
    Column {
        Guarded(SpaceAction.EDIT, role, {}) { reason, onClick -> TLListRow("改名称和房间", onClick = onClick, trailing = { LockIcon(reason) }) }
        GuardedButton("新建房间", SpaceAction.EDIT, role, {})
        GuardedButton("没有资源权限，不显示", SpaceAction.BIND_DEVICE, role, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun GuardedPreview() = TLTheme { Samples(SpaceRole.ADMIN) }

@Preview(showBackground = true)
@Composable
private fun GuardedLockedPreview() = TLTheme { Samples(SpaceRole.MEMBER) }
