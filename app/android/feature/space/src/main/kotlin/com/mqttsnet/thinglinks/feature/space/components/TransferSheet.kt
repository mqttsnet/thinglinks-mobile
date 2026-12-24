package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLAvatar
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLSheet
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceMember

/**
 * 转让空间：选一位成员
 *
 * @param members 不包括自己
 * @param onChoose 选好后要先确认，后两个参数是确认的说明和按钮文字
 */
@Composable
internal fun TransferSheet(visible: Boolean, members: List<SpaceMember>, onClose: () -> Unit, onChoose: (member: SpaceMember, message: String, action: String) -> Unit) =
    TLSheet(visible, stringResource(R.string.space_transfer_title), onClose) {
        if (members.isEmpty()) TLStateView(TLStateKind.Empty, title = stringResource(R.string.space_transfer_empty))
        val action = stringResource(R.string.space_transfer_action)
        members.forEach { member ->
            val name = member.displayName()
            val message = stringResource(R.string.space_transfer_confirm, name)
            TLListRow(name, onClick = { onChoose(member, message, action) }, leading = { TLAvatar(name) }, trailing = { RoleTag(member.role) })
        }
    }

/** 没有昵称时显示“成员” */
@Composable
internal fun SpaceMember.displayName() = nickName?.ifBlank { null } ?: stringResource(R.string.space_role_member)

@Preview
@Composable
private fun TransferSheetPreview() = TLTheme { TransferSheet(visible = true, listOf(SpaceMember("2", "阿泽", 1), SpaceMember("3", "星野", 0)), {}) { _, _, _ -> } }
