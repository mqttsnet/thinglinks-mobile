package com.mqttsnet.thinglinks.feature.space

import android.content.ClipData
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.Choice
import com.mqttsnet.thinglinks.feature.space.components.ChoiceOption
import com.mqttsnet.thinglinks.feature.space.components.SectionTitle
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.Notice
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.rememberNotice
import kotlinx.coroutines.launch

/** @param onClosed 空间已经不存在，回到空间列表 */
@Composable
fun SpaceInviteScreen(model: SpaceInviteViewModel, onClosed: () -> Unit, onBack: () -> Unit) {
    val space by model.detail.state.collectAsStateWithLifecycle()
    val accessState by model.access.collectAsStateWithLifecycle()
    val state by model.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val notice = rememberNotice(model.submission)
    ScreenScaffold(stringResource(R.string.space_invite_title), onBack = onBack, notice = notice) {
        LoadStateContent(space, model.detail::load) {
            val assignAdmin = accessState.access.check(SpaceAction.ASSIGN_ADMIN, it.role)
            SectionTitle(stringResource(R.string.space_invite_role))
            Choice(
                listOfNotNull(
                    ChoiceOption(stringResource(R.string.space_role_member), !state.admin) { model.setAdmin(false) },
                    if (assignAdmin == Permission.HIDDEN) {
                        null
                    } else {
                        ChoiceOption(stringResource(R.string.space_role_admin), state.admin, guarded(assignAdmin, notice) { model.setAdmin(true) })
                    },
                ),
            )
            SectionTitle(stringResource(R.string.space_invite_expire))
            Choice(InviteExpiry.entries.map { expiry -> ChoiceOption(stringResource(expiry.label), expiry == state.expiry) { model.setExpiry(expiry) } })
            TLButton(stringResource(R.string.space_invite_create), model::create, Modifier.fillMaxWidth(), loading = pending != null)
            state.invitation?.let { invitation -> InvitationCard(invitation, notice) }
        }
    }
    SpaceGoneDialog(space, onClosed)
}

@Composable
private fun InvitationCard(invitation: SpaceInvitation, notice: Notice) {
    val colors = TLTheme.colors
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.space_invite_code)
    val copied = stringResource(UiR.string.common_copied)
    TLCard {
        Column(Modifier.padding(TLSize.space4), verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
            Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(TLSize.space1)) {
                Text(label, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                SelectionContainer { Text(invitation.token, color = colors.textPrimary, style = MaterialTheme.typography.titleLarge) }
                Text(stringResource(R.string.space_invite_hint, invitation.expireTime), color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            TLButton(
                stringResource(UiR.string.common_copy),
                {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, invitation.token)))
                        // 安卓 13 起由系统提示已复制
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) notice.show(copied)
                    }
                },
                Modifier.fillMaxWidth(),
                TLButtonVariant.Secondary,
            )
        }
    }
}
