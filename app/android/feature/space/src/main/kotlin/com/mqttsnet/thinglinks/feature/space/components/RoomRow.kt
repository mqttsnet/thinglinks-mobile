package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.DeviceGroup
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceRoom
import com.mqttsnet.thinglinks.ui.ReorderButtons

/**
 * 房间管理里的一行：调整顺序，以及 [menu] 里的重命名和删除
 *
 * @param onMove 移到第几个。传 null 时不能调整顺序
 */
@Composable
internal fun RoomRow(room: SpaceRoom, group: DeviceGroup, index: Int, count: Int, onMove: ((to: Int) -> Unit)?, modifier: Modifier = Modifier, menu: @Composable () -> Unit) =
    TLCard(modifier) {
        TLListRow(room.roomName, detail = group.summary(), trailing = {
            ReorderButtons(room.roomName, index, count, onMove = { onMove?.invoke(it) }, enabled = onMove != null)
            menu()
        })
    }

/** 删除房间的确认说明，里面有设备时说明设备会怎样 */
@Composable
internal fun DeviceGroup.deleteMessage(name: String) =
    if (devices.isEmpty()) stringResource(R.string.room_delete_confirm, name) else stringResource(R.string.room_delete_confirm_with_devices, name, devices.size)

@Preview
@Composable
private fun RoomRowPreview() = TLTheme { RoomRow(SpaceRoom("r1", "一号温室"), DeviceGroup(null, emptyList()), index = 0, count = 2, onMove = {}) {} }
