package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLAvatar
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceMember

/**
 * 转让空间：选一位成员
 *
 * @param members 不包括自己
 * @param onChoose 选好后要先确认，后两个参数是确认的说明和按钮文字
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransferSheet(members: List<SpaceMember>, onDismiss: () -> Unit, onChoose: (member: SpaceMember, message: String, action: String) -> Unit) =
    ModalBottomSheet(onDismiss, containerColor = TLTheme.colors.surfaceCard) {
        TransferMembers(members) { member, message, action ->
            onDismiss()
            onChoose(member, message, action)
        }
    }

@Composable
private fun TransferMembers(members: List<SpaceMember>, onChoose: (SpaceMember, String, String) -> Unit) = Column {
    Text(
        stringResource(R.string.space_transfer_title),
        Modifier.padding(horizontal = TLSize.space4, vertical = TLSize.space2).semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
    if (members.isEmpty()) TLStateView(TLStateKind.Empty, title = stringResource(R.string.space_transfer_empty))
    val action = stringResource(R.string.space_transfer_action)
    LazyColumn {
        items(members, key = { it.userId }) { member ->
            val name = member.displayName()
            val message = stringResource(R.string.space_transfer_confirm, name)
            TLListRow(name, onClick = { onChoose(member, message, action) }, leading = { TLAvatar(name) }, trailing = { RoleTag(member.role) })
        }
    }
}

/** 没有昵称时显示“成员” */
@Composable
internal fun SpaceMember.displayName() = nickName?.ifBlank { null } ?: stringResource(R.string.space_role_member)

@Preview(showBackground = true)
@Composable
private fun TransferMembersPreview() = TLTheme { TransferMembers(listOf(SpaceMember("2", "阿泽", 1), SpaceMember("3", "星野", 0))) { _, _, _ -> } }
