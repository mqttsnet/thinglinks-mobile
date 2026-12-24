package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.R

/** 空间详情右上角的菜单。退出和删除要先确认 */
@Composable
internal fun SpaceMenu(
    check: (SpaceAction) -> Permission,
    toast: TLToastState,
    onEdit: () -> Unit,
    onTransfer: () -> Unit,
    onLeave: () -> Unit,
    onDelete: () -> Unit,
    confirm: (Confirmation) -> Unit,
) {
    val leave = stringResource(R.string.space_leave)
    val leaveMessage = stringResource(R.string.space_leave_confirm)
    val delete = stringResource(R.string.space_delete)
    val deleteMessage = stringResource(R.string.space_delete_confirm)
    MoreMenu(
        stringResource(R.string.space_detail_more),
        toast,
        listOf(
            MenuAction(stringResource(R.string.space_edit_title), check(SpaceAction.EDIT), onClick = onEdit),
            MenuAction(stringResource(R.string.space_transfer_title), check(SpaceAction.TRANSFER), onClick = onTransfer),
            MenuAction(leave, check(SpaceAction.LEAVE), danger = true) { confirm(Confirmation(leaveMessage, leave, run = onLeave)) },
            MenuAction(delete, check(SpaceAction.DELETE), danger = true) { confirm(Confirmation(deleteMessage, delete, run = onDelete)) },
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun SpaceMenuPreview() = TLTheme { SpaceMenu({ Permission.GRANTED }, rememberToastState(), {}, {}, {}, {}, {}) }
