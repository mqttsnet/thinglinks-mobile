package com.mqttsnet.thinglinks.feature.space

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.components.Confirmation
import com.mqttsnet.thinglinks.feature.space.components.ConfirmationDialog
import com.mqttsnet.thinglinks.feature.space.components.MembersCard
import com.mqttsnet.thinglinks.feature.space.components.RoomTile
import com.mqttsnet.thinglinks.feature.space.components.SpaceHeader
import com.mqttsnet.thinglinks.feature.space.components.SpaceMenu
import com.mqttsnet.thinglinks.feature.space.components.TransferSheet
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.DeviceCard
import com.mqttsnet.thinglinks.ui.Guarded
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.ListScaffold
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LocalMenus
import com.mqttsnet.thinglinks.ui.LockIcon
import com.mqttsnet.thinglinks.ui.ReloadEffect
import com.mqttsnet.thinglinks.ui.SectionTitle
import com.mqttsnet.thinglinks.ui.SpaceGoneDialog
import com.mqttsnet.thinglinks.ui.TextAction
import com.mqttsnet.thinglinks.ui.TileGrid
import com.mqttsnet.thinglinks.ui.hasHome
import com.mqttsnet.thinglinks.ui.loadState
import com.mqttsnet.thinglinks.ui.rememberToast

/** 从空间详情能打开的页面 */
class SpaceDetailRoutes(
    val edit: () -> Unit,
    val members: () -> Unit,
    val invite: () -> Unit,
    val room: (id: String) -> Unit,
    val manageRooms: () -> Unit,
    val device: (id: String) -> Unit,
    val bindDevice: () -> Unit,
)

/** @param onClosed 空间已经退出、删除或不存在，离开和它有关的页面 */
@Composable
fun SpaceDetailScreen(model: SpaceDetailViewModel, routes: SpaceDetailRoutes, onClosed: () -> Unit, onBack: () -> Unit) {
    val state by model.detail.state.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    val onHome by model.onHome.collectAsStateWithLifecycle()
    val closed by model.closed.collectAsStateWithLifecycle()
    val transferred = stringResource(R.string.space_transfer_done)
    val toast = rememberToast(model.submission) { key -> transferred.takeIf { key == SpaceDetailViewModel.TRANSFER } }
    var confirmation by remember { mutableStateOf<Confirmation?>(null) }
    var transferring by remember { mutableStateOf(false) }
    ReloadEffect(load = model.detail::load)
    LaunchedEffect(closed) { if (closed) onClosed() }

    val content = (state as? LoadState.Loaded)?.value
    val hasHome = LocalMenus.current.hasHome
    ListScaffold(
        content?.space?.spaceName.orEmpty(),
        onBack = onBack,
        toast = toast,
        busy = pending != null,
        actions = { if (content != null) SpaceMenu(content.space.role, routes.edit, { transferring = true }, model::leave, model::delete) { confirmation = it } },
    ) {
        loadState(state, model.detail::load) { (space, _) ->
            item { SpaceHeader(space, onHome, if (hasHome) model::showOnHome else null) }
            item { SectionTitle(stringResource(R.string.space_detail_members)) }
            item { MembersCard(space.members, space.role, routes.members, routes.invite) }
            val groups = space.deviceGroups()
            item { RoomSection(groups.filter { it.room != null }, space.role, routes.room, routes.manageRooms) }
            deviceItems(groups.filter { it.devices.isNotEmpty() }, routes.device)
            item {
                Guarded(SpaceAction.BIND_DEVICE, space.role, routes.bindDevice) { reason, onClick ->
                    TLCard {
                        TLListRow(stringResource(R.string.space_bind_title), onClick = onClick, leading = { IconBadge(TLIcons.Link) }, trailing = { LockIcon(reason) })
                    }
                }
            }
        }
    }
    val others = content?.run { space.members.filter { it.userId != myId } }.orEmpty()
    TransferSheet(visible = transferring && content != null, others, onClose = { transferring = false }) { member, message, action ->
        transferring = false
        confirmation = Confirmation(message, action) { model.transfer(member.userId) }
    }
    ConfirmationDialog(confirmation) { confirmation = null }
    SpaceGoneDialog(state, onClosed)
}

/** @param role 我在这个空间里的身份 */
@Composable
private fun RoomSection(rooms: List<DeviceGroup>, role: SpaceRole, onOpen: (id: String) -> Unit, onManage: () -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space2)) {
        SectionTitle(stringResource(R.string.space_detail_rooms)) {
            Guarded(SpaceAction.EDIT, role, onManage) { reason, onClick -> TextAction(stringResource(R.string.room_manage), onClick, reason) }
        }
        if (rooms.isEmpty()) Hint(stringResource(R.string.room_empty))
        TileGrid(rooms) { group, modifier -> group.room?.let { room -> RoomTile(room.roomName, group, { onOpen(room.id) }, modifier) } }
    }

private fun LazyListScope.deviceItems(groups: List<DeviceGroup>, onOpen: (id: String) -> Unit) {
    item { SectionTitle(stringResource(R.string.space_detail_devices)) }
    if (groups.isEmpty()) item { Hint(stringResource(R.string.space_detail_devices_empty)) }
    groups.forEach { group ->
        item { Hint(group.room?.roomName ?: stringResource(R.string.space_detail_unassigned)) }
        items(group.devices, key = { it.deviceIdentification }) { device ->
            DeviceCard(device.displayName, device.productName, device.connectStatus, onClick = { onOpen(device.deviceIdentification) })
        }
    }
}

@Composable
private fun Hint(text: String) = Text(text, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)

@Preview
@Composable
private fun DeviceItemsPreview() = TLTheme {
    val space = SpaceDetail("1", "示范园", rooms = listOf(SpaceRoom("r1", "一号温室")), devices = listOf(SpaceDevice("d1", "温湿度", roomId = "r1"), SpaceDevice("d2", "网关")))
    ListScaffold("示范园") {
        item { RoomSection(space.deviceGroups().filter { it.room != null }, SpaceRole.OWNER, {}, {}) }
        deviceItems(space.deviceGroups(), {})
    }
}
