package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.DeviceGroup
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.ui.IconBadge

/** 空间详情里两列的房间卡片 */
@Composable
internal fun RoomTile(name: String, group: DeviceGroup, onClick: () -> Unit, modifier: Modifier = Modifier) = TLCard(modifier) {
    Column(Modifier.fillMaxSize().clickable(role = Role.Button, onClick = onClick).padding(TLSize.space4), Arrangement.spacedBy(TLSize.space1)) {
        IconBadge(TLIcons.Door, Modifier.padding(bottom = TLSize.space1), muted = group.devices.isEmpty())
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(group.summary(), color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun DeviceGroup.summary() =
    if (devices.isEmpty()) stringResource(R.string.room_devices_empty) else stringResource(R.string.room_devices, devices.size, online)

@Preview
@Composable
private fun RoomTilePreview() = TLTheme { RoomTile("一号温室", DeviceGroup(null, emptyList()), {}) }
