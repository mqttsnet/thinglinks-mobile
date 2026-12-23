package com.mqttsnet.thinglinks.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 卡片里的图标，带浅色底。[muted] 用在离线设备这类不需要强调的地方 */
@Composable
fun IconBadge(@DrawableRes icon: Int, modifier: Modifier = Modifier, muted: Boolean = false) {
    val colors = TLTheme.colors
    Box(
        modifier.size(40.dp).background(if (muted) colors.surfaceInset else colors.brandSoft, RoundedCornerShape(TLSize.radiusM)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = if (muted) colors.textSecondary else colors.brand)
    }
}

@Preview
@Composable
private fun IconBadgePreview() = TLTheme { IconBadge(TLIcons.Gateway) }
