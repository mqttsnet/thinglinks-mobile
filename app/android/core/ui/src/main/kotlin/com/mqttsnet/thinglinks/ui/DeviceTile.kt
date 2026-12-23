package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 首页两列的设备卡片 */
@Composable
fun DeviceTile(name: String, status: ConnectStatus, onClick: () -> Unit, modifier: Modifier = Modifier, gateway: Boolean = false) = TLCard(modifier) {
    Column(Modifier.fillMaxSize().clickable(role = Role.Button, onClick = onClick).padding(TLSize.space4), Arrangement.spacedBy(TLSize.space1)) {
        IconBadge(if (gateway) TLIcons.Gateway else TLIcons.Chip, muted = status != ConnectStatus.ONLINE)
        Spacer(Modifier.height(TLSize.space1))
        Text(name, color = TLTheme.colors.textPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        ConnectionDot(status)
    }
}

@Preview
@Composable
private fun DeviceTilePreview() = TLTheme {
    Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        DeviceTile("一号温室温湿度", ConnectStatus.ONLINE, {}, Modifier.weight(1f))
        DeviceTile("园区网关", ConnectStatus.OFFLINE, {}, Modifier.weight(1f), gateway = true)
    }
}
