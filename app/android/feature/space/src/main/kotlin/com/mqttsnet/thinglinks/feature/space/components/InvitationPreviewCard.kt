package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationPreview
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.serverTime

/** 加入前给用户确认的内容 */
@Composable
internal fun InvitationPreviewCard(invitation: SpaceInvitationPreview, busy: Boolean, onJoin: () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
    TLCard {
        Row(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3), Alignment.CenterVertically) {
            SpaceThumb()
            Text(invitation.spaceName, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        }
        invitation.inviterNickName?.ifBlank { null }?.let { InfoRow(stringResource(R.string.space_join_preview_inviter), it) }
        InfoRow(stringResource(R.string.space_join_preview_role), stringResource(invitation.role.label))
        InfoRow(stringResource(R.string.space_join_preview_expire), serverTime(invitation.expireTime))
    }
    TLButton(stringResource(R.string.space_join_action), onJoin, Modifier.fillMaxWidth(), loading = busy)
}

@Preview
@Composable
private fun InvitationPreviewCardPreview() = TLTheme { InvitationPreviewCard(SpaceInvitationPreview("示范园", "小禾", "2026-12-23 20:00:00", 0), busy = false) {} }
