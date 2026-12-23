package com.mqttsnet.thinglinks.feature.space

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.ui.Notice

/** 空间身份不够时保留入口，点了只提示原因。没有资源权限（HIDDEN）的入口由调用方隐藏 */
@Composable
internal fun guarded(permission: Permission, notice: Notice, action: () -> Unit): () -> Unit {
    val reason = when (permission) {
        Permission.NEEDS_ADMIN -> stringResource(R.string.space_permission_needs_admin)
        Permission.NEEDS_OWNER -> stringResource(R.string.space_permission_needs_owner)
        Permission.GRANTED, Permission.HIDDEN -> return action
    }
    return { notice.show(reason) }
}

internal val SpaceRole.label
    get() = when (this) {
        SpaceRole.UNKNOWN -> R.string.space_role_unknown
        SpaceRole.MEMBER -> R.string.space_role_member
        SpaceRole.ADMIN -> R.string.space_role_admin
        SpaceRole.OWNER -> R.string.space_role_owner
    }
