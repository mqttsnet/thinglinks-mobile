package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLAvatar
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceMember
import com.mqttsnet.thinglinks.feature.space.SpaceRole

/** @param onRemove 要先确认，两个参数是确认的说明和按钮文字 */
@Composable
internal fun MemberRow(
    member: SpaceMember,
    me: Boolean,
    check: (SpaceAction) -> Permission,
    toast: TLToastState,
    onSetAdmin: (Boolean) -> Unit,
    onRemove: (message: String, action: String) -> Unit,
) {
    val name = member.displayName()
    val admin = member.role == SpaceRole.ADMIN
    val remove = stringResource(R.string.space_member_remove)
    val removeMessage = stringResource(R.string.space_member_remove_confirm, name)
    TLListRow(name, leading = { TLAvatar(name) }, trailing = {
        if (me) TLTag(stringResource(R.string.space_member_me))
        RoleTag(member.role)
        MoreMenu(
            stringResource(R.string.space_member_actions, name),
            toast,
            listOf(
                MenuAction(stringResource(if (admin) R.string.space_member_unset_admin else R.string.space_member_set_admin), check(SpaceAction.ASSIGN_ADMIN)) { onSetAdmin(!admin) },
                MenuAction(remove, check(SpaceAction.MANAGE_MEMBERS), danger = true) { onRemove(removeMessage, remove) },
            ),
        )
    })
}

@Preview
@Composable
private fun MemberRowPreview() = TLTheme {
    TLCard {
        MemberRow(SpaceMember("1", "小禾", 2), me = true, { Permission.HIDDEN }, rememberToastState(), {}, { _, _ -> })
        MemberRow(SpaceMember("2", "名称很长的成员阿泽", 1), me = false, { Permission.GRANTED }, rememberToastState(), {}, { _, _ -> })
    }
}
