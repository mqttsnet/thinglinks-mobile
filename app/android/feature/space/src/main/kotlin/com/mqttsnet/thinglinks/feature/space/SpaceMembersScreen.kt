package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.Confirmation
import com.mqttsnet.thinglinks.feature.space.components.ConfirmationDialog
import com.mqttsnet.thinglinks.feature.space.components.InvitationRow
import com.mqttsnet.thinglinks.feature.space.components.MemberRow
import com.mqttsnet.thinglinks.feature.space.components.RoleGuide
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.guarded
import com.mqttsnet.thinglinks.ui.rememberToast

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun SpaceMembersScreen(model: SpaceMembersViewModel, onInvite: () -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.content.state.collectAsStateWithLifecycle()
    val accessState by model.access.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val revoked = stringResource(R.string.space_invite_revoked)
    val toast = rememberToast(model.submission) { key -> revoked.takeIf { key == SpaceMembersViewModel.REVOKE } }
    var confirmation by remember { mutableStateOf<Confirmation?>(null) }
    val access = accessState.access
    val manage = (state as? LoadState.Loaded)?.value?.let { access.check(SpaceAction.MANAGE_MEMBERS, it.space.role) } ?: Permission.HIDDEN
    ReloadEffect(load = model.content::load)
    ReloadEffect(manage) { if (manage == Permission.GRANTED) model.invitations.load() }
    ScreenScaffold(stringResource(R.string.space_detail_members), onBack = onBack, toast = toast, busy = pending != null) {
        LoadStateContent(state, model.content::load) { (space, myId) ->
            TLCard {
                space.members.forEach { member ->
                    val me = member.userId == myId
                    MemberRow(
                        member,
                        me,
                        // 自己不能对自己做成员管理
                        check = { if (me) Permission.HIDDEN else access.checkMember(it, space.role, member.role) },
                        toast,
                        onSetAdmin = { model.setAdmin(member.userId, it) },
                        onRemove = { message, action -> confirmation = Confirmation(message, action) { model.removeMember(member.userId) } },
                    )
                }
            }
            if (manage == Permission.GRANTED) Invitations(model) { confirmation = it }
            SectionTitle(stringResource(R.string.space_member_roles))
            RoleGuide()
            if (manage != Permission.HIDDEN) {
                TLButton(stringResource(R.string.space_invite_title), guarded(manage, toast, onInvite), Modifier.fillMaxWidth())
            }
        }
    }
    ConfirmationDialog(confirmation) { confirmation = null }
    SpaceGoneDialog(state, onClosed)
}

/** 没有时整块不显示；加载失败时只影响这一块 */
@Composable
private fun Invitations(model: SpaceMembersViewModel, confirm: (Confirmation) -> Unit) {
    val state by model.invitations.state.collectAsStateWithLifecycle()
    if ((state as? LoadState.Loaded)?.value?.isEmpty() == true) return
    SectionTitle(stringResource(R.string.space_member_invitations))
    LoadStateContent(state, model.invitations::load, loading = { TLSkeleton(TLSkeletonShape.Card, rows = 1) }) { invitations ->
        TLCard {
            invitations.forEach { invitation ->
                InvitationRow(invitation, onRevoke = { message, action -> confirm(Confirmation(message, action) { model.revoke(invitation.id) }) })
            }
        }
    }
}

@Preview
@Composable
private fun SpaceMembersPreview() = TLTheme {
    ScreenScaffold("成员", onBack = {}) {
        TLCard { MemberRow(SpaceMember("1", "小禾", 2), me = true, { Permission.HIDDEN }, rememberToastState(), {}, { _, _ -> }) }
        TLCard { InvitationRow(SpaceInvitationRecord("1", "小禾", expireTime = "2026-12-23 20:00:00", memberType = 0)) { _, _ -> } }
        RoleGuide()
    }
}
