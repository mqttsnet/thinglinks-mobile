package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.HeroColors
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

enum class TLCardTone {
    /** 普通卡 */
    Plain,

    /** 重点卡，每屏最多一张。里面的文字和图标自动变白 */
    Hero,

    /** 提示卡 */
    Tint,

    /** 要注意的提示卡 */
    Warn,
}

/** 小标签和头像在不同底色上要换颜色，否则看不出边界 */
internal val LocalCardTone = staticCompositionLocalOf { TLCardTone.Plain }

/** 整张卡片可以点击时，把 `clickable` 写在里面，水波纹才不会超出圆角 */
@Composable
fun TLCard(modifier: Modifier = Modifier, tone: TLCardTone = TLCardTone.Plain, content: @Composable ColumnScope.() -> Unit) {
    val colors = TLTheme.colors
    val shape = RoundedCornerShape(TLSize.radiusL)
    val surface = when (tone) {
        TLCardTone.Plain -> cardShadow(shape).clip(shape).background(colors.surfaceCard)
        TLCardTone.Hero -> cardShadow(shape).clip(shape).background(Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd)))
        TLCardTone.Tint -> Modifier.clip(shape).background(colors.brandSoft)
        TLCardTone.Warn -> Modifier.clip(shape).background(colors.warnSoft)
    }
    CompositionLocalProvider(LocalCardTone provides tone, LocalContentColor provides colors.textPrimary) {
        val card = @Composable { Column(modifier.fillMaxWidth().then(surface), content = content) }
        if (tone == TLCardTone.Hero) HeroColors(card) else card()
    }
}

@Preview
@Composable
private fun TLCardPreview() = TLTheme { Tones() }

@Preview
@Composable
private fun TLCardDarkPreview() = TLTheme(dark = true) { Tones() }

@Composable
private fun Tones() = Column(Modifier.background(TLTheme.colors.surfacePage).padding(TLSize.space4), verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
    TLCard(tone = TLCardTone.Hero) {
        TLListRow("示例企业", detail = "138****0000", onClick = {}, trailing = { TLTag("默认") })
        TLButton("在首页显示", {}, Modifier.padding(TLSize.space4))
    }
    TLCard { TLListRow("客厅", detail = "3 台设备") }
    TLCard(tone = TLCardTone.Tint) { TLListRow("把常看的设备放到这里") }
    TLCard(tone = TLCardTone.Warn) { TLListRow("还没有开通 App 功能", detail = "请联系企业管理员") }
}
