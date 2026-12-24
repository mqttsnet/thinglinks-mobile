package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.strings.R

/** 空间身份不够时保留入口，点了只提示原因。没有资源权限（HIDDEN）的入口由调用方隐藏 */
@Composable
fun guarded(permission: Permission, toast: TLToastState, action: () -> Unit): () -> Unit {
    val reason = when (permission) {
        Permission.NEEDS_ADMIN -> stringResource(R.string.space_permission_needs_admin)
        Permission.NEEDS_OWNER -> stringResource(R.string.space_permission_needs_owner)
        Permission.GRANTED, Permission.HIDDEN -> return action
    }
    return { toast.show(reason) }
}
