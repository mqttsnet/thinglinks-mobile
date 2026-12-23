package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.DeviceCounts
import com.mqttsnet.thinglinks.feature.home.R
import com.mqttsnet.thinglinks.ui.ConnectionDot

/** 空间里的设备在线情况。比例条只是图形，三个数由图例读出来 */
@Composable
internal fun OverviewCard(counts: DeviceCounts) = TLCard {
    Column(Modifier.padding(TLSize.space4).semantics(mergeDescendants = true) {}, Arrangement.spacedBy(TLSize.space3)) {
        FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            OnlineText(counts.online, Modifier.alignByBaseline())
            Text(
                stringResource(R.string.home_overview_total, counts.total),
                Modifier.alignByBaseline(),
                color = TLTheme.colors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        ProportionBar(counts)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(TLSize.space4), verticalArrangement = Arrangement.spacedBy(TLSize.space1)) {
            ConnectionDot(ConnectStatus.ONLINE, text = stringResource(R.string.home_overview_legend_online, counts.online))
            ConnectionDot(ConnectStatus.OFFLINE, text = stringResource(R.string.home_overview_legend_offline, counts.offline))
            ConnectionDot(ConnectStatus.UNCONNECTED, text = stringResource(R.string.home_overview_legend_unconnected, counts.unconnected))
        }
    }
}

/** “3 台设备在线”，只把数字放大 */
@Composable
private fun OnlineText(online: Int, modifier: Modifier) {
    val text = stringResource(R.string.home_overview_online, online)
    val number = MaterialTheme.typography.displaySmall
    val styled = buildAnnotatedString {
        append(text)
        val start = text.indexOf("$online")
        if (start >= 0) addStyle(SpanStyle(fontSize = number.fontSize, fontWeight = FontWeight.Bold), start, start + "$online".length)
    }
    Text(styled, modifier, style = MaterialTheme.typography.titleMedium.copy(lineHeight = number.lineHeight))
}

@Composable
private fun ProportionBar(counts: DeviceCounts) {
    val colors = TLTheme.colors
    Row(Modifier.fillMaxWidth().height(8.dp).background(colors.surfaceTrack, CircleShape), Arrangement.spacedBy(2.dp)) {
        val parts = listOf(
            counts.online to Modifier.background(colors.okDot, CircleShape),
            counts.offline to Modifier.background(colors.mutedDot, CircleShape),
            counts.unconnected to Modifier.background(colors.surfaceCard, CircleShape).border(1.5.dp, colors.mutedDot, CircleShape),
        )
        parts.forEach { (count, look) -> if (count > 0) Box(Modifier.weight(count.toFloat()).fillMaxHeight().then(look)) }
        // 状态未知的部分留空，露出底色
        val unknown = counts.total - counts.online - counts.offline - counts.unconnected
        if (unknown > 0) Box(Modifier.weight(unknown.toFloat()))
    }
}

@Preview
@Composable
private fun OverviewCardPreview() = TLTheme { OverviewCard(DeviceCounts(total = 12, online = 8, offline = 3, unconnected = 1)) }

@Preview(fontScale = 1.8f)
@Composable
private fun OverviewCardDarkPreview() = TLTheme(dark = true) { OverviewCard(DeviceCounts(total = 5, online = 0, offline = 2, unconnected = 2)) }
