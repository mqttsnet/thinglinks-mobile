package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 两列小卡片，同一行等高。系统字号很大时改成一列，避免文字被截断 */
@Composable
fun <T> TileGrid(items: List<T>, modifier: Modifier = Modifier, tile: @Composable (T, Modifier) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > 1.3f) 1 else 2
    Column(modifier, Arrangement.spacedBy(TLSize.space3)) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(TLSize.space3)) {
                row.forEach { tile(it, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Preview(fontScale = 1.2f)
@Composable
private fun TileGridPreview() = TLTheme {
    TileGrid(listOf("一号温室温湿度", "水泵", "网关")) { name, modifier -> DeviceTile(name, ConnectStatus.ONLINE, {}, modifier) }
}
