package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.MenuAction
import com.mqttsnet.thinglinks.feature.space.components.MoreMenu
import com.mqttsnet.thinglinks.feature.space.components.SectionTitle
import com.mqttsnet.thinglinks.ui.ConfirmDialog
import com.mqttsnet.thinglinks.ui.DeviceCard
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.Notice
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.rememberNotice

/** 等待二次确认的操作 */
private class Confirmation(val message: String, val action: String, val run: () -> Unit)

/** @param onClosed 空间已经退出、删除或不存在，回到空间列表 */
@Composable
fun SpaceDetailScreen(model: SpaceDetailViewModel, onEdit: () -> Unit, onInvite: () -> Unit, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.detail.state.collectAsStateWithLifecycle()
    val accessState by model.access.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val closed by model.closed.collectAsStateWithLifecycle()
    val notice = rememberNotice(model.submission)
    var confirmation by remember { mutableStateOf<Confirmation?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { model.detail.load() }
    LaunchedEffect(closed) { if (closed) onClosed() }

    val role = (state as? LoadState.Loaded)?.value?.space?.role
    ScreenScaffold(
        title = "",
        onBack = onBack,
        notice = notice,
        busy = pending != null,
        actions = { if (role != null) SpaceMenu({ accessState.access.check(it, role) }, notice, onEdit, model, confirm = { confirmation = it }) },
    ) {
        LoadStateContent(state, model.detail::load) { (space, myId) ->
            val colors = TLTheme.colors
            Text(space.spaceName, Modifier.semantics { heading() }, color = colors.textPrimary, style = MaterialTheme.typography.headlineSmall)
            space.fullName?.ifBlank { null }?.let { Text(it, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium) }

            SectionTitle(stringResource(R.string.space_detail_devices))
            if (space.devices.isEmpty()) {
                Text(stringResource(R.string.space_detail_devices_empty), color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            space.devices.forEach { DeviceCard(it.deviceName ?: it.deviceIdentification, it.productName, it.connectStatus) }

            SectionTitle(stringResource(R.string.space_detail_members))
            TLCard {
                space.members.forEach { member ->
                    val check = { action: SpaceAction ->
                        if (member.userId == myId) Permission.HIDDEN else accessState.access.checkMember(action, space.role, member.role)
                    }
                    MemberRow(member, check, notice, model, confirm = { confirmation = it })
                }
            }
            val invite = accessState.access.check(SpaceAction.MANAGE_MEMBERS, space.role)
            if (invite != Permission.HIDDEN) {
                TLButton(stringResource(R.string.space_invite_title), guarded(invite, notice, onInvite), Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
            }
        }
    }
    confirmation?.let { ConfirmDialog(it.message, it.action, it.run, onDismiss = { confirmation = null }, danger = true) }
    SpaceGoneDialog(state, onClosed)
}

@Composable
private fun SpaceMenu(check: (SpaceAction) -> Permission, notice: Notice, onEdit: () -> Unit, model: SpaceDetailViewModel, confirm: (Confirmation) -> Unit) {
    val leave = stringResource(R.string.space_leave)
    val leaveMessage = stringResource(R.string.space_leave_confirm)
    val delete = stringResource(R.string.space_delete)
    val deleteMessage = stringResource(R.string.space_delete_confirm)
    MoreMenu(
        stringResource(R.string.space_detail_more),
        notice,
        listOf(
            MenuAction(stringResource(R.string.space_edit_title), check(SpaceAction.EDIT), onClick = onEdit),
            MenuAction(leave, check(SpaceAction.LEAVE), danger = true) { confirm(Confirmation(leaveMessage, leave, model::leave)) },
            MenuAction(delete, check(SpaceAction.DELETE), danger = true) { confirm(Confirmation(deleteMessage, delete, model::delete)) },
        ),
    )
}

@Composable
private fun MemberRow(member: SpaceMember, check: (SpaceAction) -> Permission, notice: Notice, model: SpaceDetailViewModel, confirm: (Confirmation) -> Unit) {
    val name = member.nickName ?: stringResource(R.string.space_role_member)
    val admin = member.role == SpaceRole.ADMIN
    val remove = stringResource(R.string.space_member_remove)
    val removeMessage = stringResource(R.string.space_member_remove_confirm, name)
    TLListRow(name, detail = stringResource(member.role.label), trailing = {
        MoreMenu(
            stringResource(R.string.space_member_actions, name),
            notice,
            listOf(
                MenuAction(stringResource(if (admin) R.string.space_member_unset_admin else R.string.space_member_set_admin), check(SpaceAction.ASSIGN_ADMIN)) {
                    model.setAdmin(member.userId, !admin)
                },
                MenuAction(remove, check(SpaceAction.MANAGE_MEMBERS), danger = true) {
                    confirm(Confirmation(removeMessage, remove) { model.removeMember(member.userId) })
                },
            ),
        )
    })
}
