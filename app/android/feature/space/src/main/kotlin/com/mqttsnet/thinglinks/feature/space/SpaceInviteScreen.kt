package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.Choice
import com.mqttsnet.thinglinks.feature.space.components.ChoiceOption
import com.mqttsnet.thinglinks.feature.space.components.Confirmation
import com.mqttsnet.thinglinks.feature.space.components.ConfirmationDialog
import com.mqttsnet.thinglinks.feature.space.components.InvitationCard
import com.mqttsnet.thinglinks.feature.space.components.rememberCopy
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.Notice
import com.mqttsnet.thinglinks.ui.RecoverEffect
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.guarded
import com.mqttsnet.thinglinks.ui.recover
import com.mqttsnet.thinglinks.ui.rememberNotice
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

/**
 * 打开页面不会自动生成，否则服务端会留下没用的邀请
 *
 * @param onClosed 空间已经不存在，离开和它有关的页面
 */
@Composable
fun SpaceInviteScreen(model: SpaceInviteViewModel, onClosed: () -> Unit, onBack: () -> Unit) {
    val space by model.detail.state.collectAsStateWithLifecycle()
    val accessState by model.access.collectAsStateWithLifecycle()
    val state by model.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val revoked = stringResource(R.string.space_invite_revoked)
    val notice = rememberNotice(model.submission) { key -> revoked.takeIf { key == SpaceInviteViewModel.REVOKE } }
    var confirmation by remember { mutableStateOf<Confirmation?>(null) }
    WatchExpiry(state.invitation?.id, model::checkExpired)
    RecoverEffect(model.detail::recover)
    ScreenScaffold(stringResource(R.string.space_invite_title), onBack = onBack, notice = notice, busy = pending == SpaceInviteViewModel.REVOKE) {
        LoadStateContent(space, model.detail::load) { detail ->
            val invitation = state.invitation
            if (invitation != null) {
                InvitationCard(
                    detail.spaceName,
                    invitation,
                    if (state.admin) SpaceRole.ADMIN else SpaceRole.MEMBER,
                    state.expired,
                    rememberCopy(notice),
                    onAgain = model::create,
                    onRevoke = { message, action -> confirmation = Confirmation(message, action, run = model::revoke) },
                )
            }
            Options(state, accessState.access.check(SpaceAction.ASSIGN_ADMIN, detail.role), notice, model::setAdmin, model::setExpiry)
            TLButton(
                stringResource(R.string.space_invite_create),
                model::create,
                Modifier.fillMaxWidth(),
                if (invitation == null) TLButtonVariant.Primary else TLButtonVariant.Secondary,
                enabled = pending == null || pending == SpaceInviteViewModel.CREATE,
                loading = pending == SpaceInviteViewModel.CREATE,
            )
        }
    }
    ConfirmationDialog(confirmation) { confirmation = null }
    SpaceGoneDialog(space, onClosed)
}

/** 每秒看一次有没有失效。从后台回来时马上再看，锁屏期间计时会停 */
@Composable
private fun WatchExpiry(invitation: String?, check: () -> Boolean) {
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner, invitation) {
        if (invitation == null) return@LaunchedEffect
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) { while (!check()) delay(1.seconds) }
    }
}

@Composable
private fun Options(state: InviteState, assignAdmin: Permission, notice: Notice, onAdmin: (Boolean) -> Unit, onExpiry: (InviteExpiry) -> Unit) {
    SectionTitle(stringResource(R.string.space_invite_role))
    val member = ChoiceOption(stringResource(R.string.space_role_member), !state.admin) { onAdmin(false) }
    val admin = ChoiceOption(stringResource(R.string.space_role_admin), state.admin, guarded(assignAdmin, notice) { onAdmin(true) })
    Choice(if (assignAdmin == Permission.HIDDEN) listOf(member) else listOf(member, admin))
    SectionTitle(stringResource(R.string.space_invite_expire))
    Choice(InviteExpiry.entries.map { expiry -> ChoiceOption(stringResource(expiry.label), expiry == state.expiry) { onExpiry(expiry) } })
}

@Preview
@Composable
private fun SpaceInvitePreview() = TLTheme { ScreenScaffold("邀请成员", onBack = {}) { Options(InviteState(admin = true), Permission.GRANTED, rememberNotice(), {}, {}) } }
