package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 卡片的柔和阴影，要放在裁剪之前。深色背景上看不出阴影，靠底色区分层次 */
@Composable
fun cardShadow(shape: Shape): Modifier {
    if (TLTheme.dark) return Modifier
    val color = TLTheme.colors.mutedDot
    return Modifier
        .dropShadow(shape, Shadow(radius = 2.dp, color = color.copy(alpha = 0.3f)))
        .dropShadow(shape, Shadow(radius = 24.dp, color = color.copy(alpha = 0.14f), spread = (-4).dp, offset = DpOffset(0.dp, 12.dp)))
}
