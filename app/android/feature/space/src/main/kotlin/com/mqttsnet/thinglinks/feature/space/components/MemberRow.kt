package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLAvatar
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.SpaceMember
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.LocalAccess

/**
 * @param me 是不是我自己，不能对自己做成员管理
 * @param role 我在这个空间里的身份
 * @param onRemove 要先确认，两个参数是确认的说明和按钮文字
 */
@Composable
internal fun MemberRow(
    member: SpaceMember,
    me: Boolean,
    role: SpaceRole,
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
        if (me) return@TLListRow
        val access = LocalAccess.current
        val setAdmin = stringResource(if (admin) R.string.space_member_unset_admin else R.string.space_member_set_admin)
        MoreMenu(
            stringResource(R.string.space_member_actions, name),
            listOf(
                MenuAction(setAdmin, access.checkMember(SpaceAction.ASSIGN_ADMIN, role, member.role)) { onSetAdmin(!admin) },
                MenuAction(remove, access.checkMember(SpaceAction.MANAGE_MEMBERS, role, member.role), danger = true) { onRemove(removeMessage, remove) },
            ),
        )
    })
}

@Preview
@Composable
private fun MemberRowPreview() = TLTheme {
    CompositionLocalProvider(LocalAccess provides Access(setOf(AppResource.SPACE_MEMBER.code))) {
        TLCard {
            MemberRow(SpaceMember("1", "小禾", 2), me = true, SpaceRole.OWNER, {}, { _, _ -> })
            MemberRow(SpaceMember("2", "名称很长的成员阿泽", 1), me = false, SpaceRole.OWNER, {}, { _, _ -> })
        }
    }
}
