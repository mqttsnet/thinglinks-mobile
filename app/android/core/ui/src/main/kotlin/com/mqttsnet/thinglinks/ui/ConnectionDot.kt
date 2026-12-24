package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R

/** 连接状态：点加文字。未连接是空心点，不只靠颜色区分 */
@Composable
fun ConnectionDot(status: ConnectStatus, modifier: Modifier = Modifier, text: String = stringResource(status.label)) {
    val colors = TLTheme.colors
    Row(modifier, Arrangement.spacedBy(TLSize.space1), Alignment.CenterVertically) {
        val dot = when (status) {
            ConnectStatus.ONLINE -> Modifier.background(colors.okDot, CircleShape)
            ConnectStatus.OFFLINE, ConnectStatus.UNKNOWN -> Modifier.background(colors.mutedDot, CircleShape)
            ConnectStatus.UNCONNECTED -> Modifier.border(1.5.dp, colors.mutedDot, CircleShape)
        }
        Box(dot.size(8.dp))
        Text(text, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
    }
}

private val ConnectStatus.label
    get() = when (this) {
        ConnectStatus.ONLINE -> R.string.device_status_online
        ConnectStatus.OFFLINE -> R.string.device_status_offline
        ConnectStatus.UNCONNECTED -> R.string.device_status_unconnected
        ConnectStatus.UNKNOWN -> R.string.device_status_unknown
    }

@Preview(showBackground = true)
@Composable
private fun ConnectionDotPreview() = TLTheme { Column { ConnectStatus.entries.forEach { ConnectionDot(it) } } }
