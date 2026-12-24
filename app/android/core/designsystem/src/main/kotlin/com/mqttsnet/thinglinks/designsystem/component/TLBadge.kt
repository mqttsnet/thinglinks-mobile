package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 数量角标，也可以只显示圆点。圆点读屏会跳过，意思要由旁边的文字说明
 *
 * @param count 0 不显示，超过 99 显示“99+”。为 null 时只显示圆点
 */
@Composable
fun TLBadge(count: Int?, modifier: Modifier = Modifier) {
    val colors = TLTheme.colors
    when {
        count == null -> Badge(modifier, colors.dangerDot)
        // 深色时底色变浅，文字跟着变深，两种都看得清
        count > 0 -> Badge(modifier, colors.dangerText, colors.surfaceCard) { Text(if (count > 99) "99+" else "$count") }
    }
}

@Composable
private fun Samples() = TLCard {
    Row(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3), Alignment.CenterVertically) {
        listOf(1, 28, 100, null, 0).forEach { TLBadge(it) }
    }
}

@Preview
@Composable
private fun TLBadgePreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLBadgeDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLBadgeLargePreview() = TLTheme { Samples() }
