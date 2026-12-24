package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.LocalAccess

/**
 * 空间详情右上角的菜单。退出和删除要先确认
 *
 * @param role 我在这个空间里的身份
 */
@Composable
internal fun SpaceMenu(
    role: SpaceRole,
    onEdit: () -> Unit,
    onTransfer: () -> Unit,
    onLeave: () -> Unit,
    onDelete: () -> Unit,
    confirm: (Confirmation) -> Unit,
) {
    val access = LocalAccess.current
    val leave = stringResource(R.string.space_leave)
    val leaveMessage = stringResource(R.string.space_leave_confirm)
    val delete = stringResource(R.string.space_delete)
    val deleteMessage = stringResource(R.string.space_delete_confirm)
    MoreMenu(
        stringResource(R.string.space_detail_more),
        listOf(
            MenuAction(stringResource(R.string.space_edit_title), access.check(SpaceAction.EDIT, role), onClick = onEdit),
            MenuAction(stringResource(R.string.space_transfer_title), access.check(SpaceAction.TRANSFER, role), onClick = onTransfer),
            MenuAction(leave, access.check(SpaceAction.LEAVE, role), danger = true) { confirm(Confirmation(leaveMessage, leave, run = onLeave)) },
            MenuAction(delete, access.check(SpaceAction.DELETE, role), danger = true) { confirm(Confirmation(deleteMessage, delete, run = onDelete)) },
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun SpaceMenuPreview() = TLTheme {
    CompositionLocalProvider(LocalAccess provides Access(setOf(AppResource.SPACE_EDIT.code))) { SpaceMenu(SpaceRole.OWNER, {}, {}, {}, {}, {}) }
}
