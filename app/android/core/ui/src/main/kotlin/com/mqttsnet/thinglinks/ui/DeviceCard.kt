package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** @param onClick 传入后可以点击，并显示箭头 */
@Composable
fun DeviceCard(name: String, product: String?, status: ConnectStatus, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val colors = TLTheme.colors
    TLCard(modifier) {
        TLListRow(
            title = name,
            detail = product,
            onClick = onClick,
            leading = { Icon(painterResource(TLIcons.Chip), contentDescription = null, tint = colors.brand) },
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space1), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).background(if (status == ConnectStatus.ONLINE) colors.okDot else colors.mutedDot, CircleShape))
                    Text(stringResource(status.label), color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            },
        )
    }
}

private val ConnectStatus.label
    get() = when (this) {
        ConnectStatus.ONLINE -> R.string.device_status_online
        ConnectStatus.OFFLINE -> R.string.device_status_offline
        ConnectStatus.UNCONNECTED -> R.string.device_status_unconnected
        ConnectStatus.UNKNOWN -> R.string.device_status_unknown
    }

@Preview
@Composable
private fun DeviceCardPreview() = TLTheme { DeviceCard("一号温室温湿度", "温湿度传感器", ConnectStatus.ONLINE) }
