package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationRecord
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.serverTime

/** @param onRevoke 要先确认，两个参数是确认的说明和按钮文字 */
@Composable
internal fun InvitationRow(invitation: SpaceInvitationRecord, onRevoke: (message: String, action: String) -> Unit) {
    val inviter = invitation.inviterNickName?.ifBlank { null }
    val expire = serverTime(invitation.expireTime)
    val action = stringResource(R.string.space_invite_revoke)
    val message = stringResource(R.string.space_invite_revoke_confirm)
    TLListRow(
        stringResource(invitation.role.label),
        detail = if (inviter == null) {
            stringResource(R.string.space_member_invitation_expire, expire)
        } else {
            stringResource(R.string.space_member_invitation_detail, inviter, expire)
        },
        trailing = {
            TextButton({ onRevoke(message, action) }, colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.dangerText)) { Text(action) }
        },
    )
}

@Preview
@Composable
private fun InvitationRowPreview() = TLTheme { TLCard { InvitationRow(SpaceInvitationRecord("1", "小禾", expireTime = "2026-12-23 20:00:00", memberType = 0)) { _, _ -> } } }
