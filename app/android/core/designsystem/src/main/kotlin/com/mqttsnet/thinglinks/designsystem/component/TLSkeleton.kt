package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mqttsnet.thinglinks.designsystem.R
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

enum class TLSkeletonShape { Text, Card, Circle }

/**
 * 首次加载时的占位。300 毫秒内加载好的不出现，避免闪一下
 *
 * @param rows 几行文字，或者几张卡片
 */
@Composable
fun TLSkeleton(shape: TLSkeletonShape, modifier: Modifier = Modifier, rows: Int = 3) {
    val inspecting = LocalInspectionMode.current
    var visible by remember { mutableStateOf(inspecting) }
    LaunchedEffect(Unit) {
        delay(300.milliseconds)
        visible = true
    }
    // 系统关闭动画时停在最后的值，不会闪动
    val alpha by rememberInfiniteTransition(label = "skeleton").animateFloat(0.5f, 1f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "alpha")
    val loading = stringResource(R.string.state_loading)
    val color = TLTheme.colors.surfaceTrack
    val line = with(LocalDensity.current) { 16.sp.toDp() }
    // 位置先占住，出现时页面不会跳
    Column(
        modifier.graphicsLayer { this.alpha = if (visible) alpha else 0f }.clearAndSetSemantics { if (visible) contentDescription = loading },
        Arrangement.spacedBy(TLSize.space3),
    ) {
        when (shape) {
            TLSkeletonShape.Circle -> Box(Modifier.size(40.dp).background(color, CircleShape))
            TLSkeletonShape.Card -> repeat(rows) { Box(Modifier.fillMaxWidth().height(104.dp).background(color, RoundedCornerShape(TLSize.radiusL))) }
            // 最后一行短一些，像一段文字
            TLSkeletonShape.Text -> repeat(rows) { Box(Modifier.fillMaxWidth(if (it > 0 && it == rows - 1) 0.6f else 1f).height(line).background(color, RoundedCornerShape(4.dp))) }
        }
    }
}

@Composable
private fun Samples() = Column(Modifier.background(TLTheme.colors.surfacePage).padding(TLSize.space4), Arrangement.spacedBy(TLSize.space5)) {
    Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        TLSkeleton(TLSkeletonShape.Circle)
        TLSkeleton(TLSkeletonShape.Text, rows = 2)
    }
    TLSkeleton(TLSkeletonShape.Card, rows = 2)
    TLCard(tone = TLCardTone.Hero) { TLSkeleton(TLSkeletonShape.Text, Modifier.padding(TLSize.space4)) }
}

@Preview
@Composable
private fun TLSkeletonPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLSkeletonDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLSkeletonLargePreview() = TLTheme { Samples() }
