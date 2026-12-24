package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLIconButton
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.ui.ConnectionDot
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.R as UiR

/** 设备的基本信息。没有的项不显示 */
@Composable
internal fun DeviceInfoCard(device: SpaceDevice, gateway: String?, onCopy: (label: String, text: String) -> Unit) = TLCard {
    Row(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3), Alignment.CenterVertically) {
        IconBadge(if (device.isGateway) TLIcons.Gateway else TLIcons.Chip)
        Column(Modifier.weight(1f)) {
            Text(device.displayName, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            ConnectionDot(device.connectStatus)
        }
    }
    device.productName?.ifBlank { null }?.let { InfoRow(stringResource(R.string.space_device_product), it) }
    val identification = stringResource(R.string.space_device_identification)
    InfoRow(identification, device.deviceIdentification) {
        CompositionLocalProvider(LocalContentColor provides TLTheme.colors.brand) {
            TLIconButton(TLIcons.Copy, stringResource(UiR.string.common_copy), { onCopy(identification, device.deviceIdentification) })
        }
    }
    // 设置了别名时，原来的名称还要能查到
    if (!device.deviceAlias.isNullOrBlank()) device.deviceName?.ifBlank { null }?.let { InfoRow(stringResource(R.string.space_device_original_name), it) }
    gateway?.let { InfoRow(stringResource(R.string.space_device_gateway), it) }
}

@Preview
@Composable
private fun DeviceInfoCardPreview() = TLTheme {
    DeviceInfoCard(SpaceDevice("sensor-0001", "TH-01", "温湿度传感器", deviceAlias = "一号温室温湿度", connectStatusValue = 1), "园区网关") { _, _ -> }
}
