package com.mqttsnet.thinglinks.ui

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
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
            trailing = { ConnectionDot(status) },
        )
    }
}

@Preview
@Composable
private fun DeviceCardPreview() = TLTheme { DeviceCard("一号温室温湿度", "温湿度传感器", ConnectStatus.ONLINE) }
