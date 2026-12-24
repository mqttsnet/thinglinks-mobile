package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLQRCode
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.SpaceInvitation
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.serverTime

/**
 * 刚生成的邀请二维码
 *
 * @param onAgain 失效后重新生成
 * @param onRevoke 要先确认，两个参数是确认的说明和按钮文字
 */
@Composable
internal fun InvitationCard(
    space: String,
    invitation: SpaceInvitation,
    role: SpaceRole,
    expired: Boolean,
    onCopy: (label: String, text: String) -> Unit,
    onAgain: () -> Unit,
    onRevoke: (message: String, action: String) -> Unit,
) = TLCard {
    val colors = TLTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(TLSize.space5).semantics { liveRegion = LiveRegionMode.Polite },
        Arrangement.spacedBy(TLSize.space3),
        Alignment.CenterHorizontally,
    ) {
        Text(space, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        val shape = RoundedCornerShape(TLSize.radiusM)
        Box(Modifier.widthIn(max = 220.dp).clip(shape).border(1.dp, colors.border, shape), Alignment.Center) {
            // 失效后不再画出来，免得还有人去扫
            if (!expired) {
                TLQRCode(invitation.qrContent, stringResource(R.string.space_invite_qr_code), Modifier.fillMaxWidth())
            } else {
                Column(
                    Modifier.fillMaxWidth().background(colors.surfaceInset).padding(vertical = 64.dp, horizontal = TLSize.space4),
                    Arrangement.spacedBy(TLSize.space3),
                    Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.space_invite_expired), style = MaterialTheme.typography.titleMedium)
                    TLButton(stringResource(R.string.space_invite_again), onAgain)
                }
            }
        }
        if (!expired) {
            val hint = stringResource(R.string.space_invite_scan_hint, stringResource(role.label))
            Text(hint, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.space_member_invitation_expire, serverTime(invitation.expireTime)),
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
            val code = stringResource(R.string.space_invite_code)
            val revoke = stringResource(R.string.space_invite_revoke)
            val revokeMessage = stringResource(R.string.space_invite_revoke_confirm)
            TLButton(stringResource(R.string.space_invite_copy_code), { onCopy(code, invitation.token) }, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
            TLButton(revoke, { onRevoke(revokeMessage, revoke) }, Modifier.fillMaxWidth(), TLButtonVariant.Danger)
        }
    }
}

private val sample = SpaceInvitation("1", "spaceInvitation", "7", "t-1", "2026-12-23 20:00:00")

@Preview
@Composable
private fun InvitationCardPreview() = TLTheme { InvitationCard("示范园", sample, SpaceRole.MEMBER, expired = false, { _, _ -> }, {}, { _, _ -> }) }

@Preview
@Composable
private fun InvitationCardExpiredPreview() = TLTheme(dark = true) { InvitationCard("示范园", sample, SpaceRole.ADMIN, expired = true, { _, _ -> }, {}, { _, _ -> }) }
