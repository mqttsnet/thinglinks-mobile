package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

enum class TLAvatarSize(internal val value: Dp) { S(28.dp), M(40.dp), L(56.dp) }

/** 用名称的第一个字当头像。名称都写在旁边，所以读屏时跳过 */
@Composable
fun TLAvatar(name: String, modifier: Modifier = Modifier, size: TLAvatarSize = TLAvatarSize.M) {
    val colors = TLTheme.colors
    val hero = LocalCardTone.current == TLCardTone.Hero
    Box(
        modifier.size(size.value).background(if (hero) colors.brandFill else colors.brandSoft, CircleShape).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // 圆的大小是固定的，字不跟随系统字号，否则会超出去
        val fontSize = with(LocalDensity.current) { (size.value * 0.42f).toSp() }
        Text(name.initial(), color = if (hero) colors.brandOn else colors.brand, fontSize = fontSize, lineHeight = fontSize, fontWeight = FontWeight.SemiBold)
    }
}

/** 名称的第一个字，不会把表情切成一半 */
fun String.initial(): String = trim().let { if (it.isEmpty()) "" else it.substring(0, it.offsetByCodePoints(0, 1)) }

@Preview
@Composable
private fun TLAvatarPreview() = TLTheme {
    TLCard {
        Row(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3), Alignment.CenterVertically) {
            TLAvatar("小禾", size = TLAvatarSize.S)
            TLAvatar("阿泽")
            TLAvatar("Lin", size = TLAvatarSize.L)
        }
    }
}
