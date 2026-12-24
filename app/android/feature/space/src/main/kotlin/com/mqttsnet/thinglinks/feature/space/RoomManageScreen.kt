package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.Confirmation
import com.mqttsnet.thinglinks.feature.space.components.ConfirmationDialog
import com.mqttsnet.thinglinks.feature.space.components.MenuAction
import com.mqttsnet.thinglinks.feature.space.components.MoreMenu
import com.mqttsnet.thinglinks.feature.space.components.RoomNameSheet
import com.mqttsnet.thinglinks.feature.space.components.RoomRow
import com.mqttsnet.thinglinks.feature.space.components.deleteMessage
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.TrackUnsaved
import com.mqttsnet.thinglinks.ui.access
import com.mqttsnet.thinglinks.ui.guarded
import com.mqttsnet.thinglinks.ui.loadState
import com.mqttsnet.thinglinks.ui.rememberToast

/** @param onClosed 空间已经不存在，离开和它有关的页面 */
@Composable
fun RoomManageScreen(model: RoomManageViewModel, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.space.state.collectAsStateWithLifecycle()
    val accessState by model.access.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val naming by model.naming.collectAsStateWithLifecycle()
    val toast = rememberToast(model.submission)
    var confirmation by remember { mutableStateOf<Confirmation?>(null) }
    ReloadEffect(load = model.space::load)
    TrackUnsaved(naming?.changed == true)
    ListScaffold(stringResource(R.string.room_manage_title), onBack = onBack, toast = toast, busy = pending != null) {
        loadState(state, model.space::load) { space ->
            val groups = space.deviceGroups().filter { it.room != null }
            val permission = accessState.access.check(SpaceAction.EDIT, space.role)
            if (groups.isEmpty()) item { TLStateView(TLStateKind.Empty, title = stringResource(R.string.room_empty)) }
            itemsIndexed(groups, key = { index, group -> group.room?.id ?: index }) { index, group ->
                val room = group.room ?: return@itemsIndexed
                val delete = stringResource(R.string.room_delete)
                val deleteMessage = group.deleteMessage(room.roomName)
                RoomRow(
                    room,
                    group,
                    index,
                    groups.size,
                    onMove = if (pending == null && permission == Permission.GRANTED) ({ model.move(index, it) }) else null,
                    modifier = Modifier.animateItem(),
                ) {
                    MoreMenu(
                        stringResource(R.string.room_actions, room.roomName),
                        toast,
                        listOf(
                            MenuAction(stringResource(R.string.room_rename), permission) { model.edit(RoomNaming(room)) },
                            MenuAction(delete, permission, danger = true) { confirmation = Confirmation(deleteMessage, delete) { model.delete(room.id) } },
                        ),
                    )
                }
            }
            if (permission != Permission.HIDDEN) {
                item { TLButton(stringResource(R.string.room_create), guarded(permission, toast) { model.edit(RoomNaming(room = null)) }, Modifier.fillMaxWidth()) }
            }
        }
    }
    RoomNameSheet(naming, saving = pending == RoomManageViewModel.NAME, model::edit, model::saveName)
    ConfirmationDialog(confirmation) { confirmation = null }
    SpaceGoneDialog(state, onClosed)
}

@Preview
@Composable
private fun RoomManagePreview() = TLTheme {
    val space = SpaceDetail("1", "示范园", rooms = listOf(SpaceRoom("r1", "一号温室"), SpaceRoom("r2", "泵房")), devices = listOf(SpaceDevice("d1", roomId = "r1")))
    ListScaffold("房间管理", onBack = {}) {
        itemsIndexed(space.deviceGroups()) { index, group -> group.room?.let { RoomRow(it, group, index, space.rooms.size, onMove = {}) {} } }
    }
}
