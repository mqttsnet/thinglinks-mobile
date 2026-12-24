package com.mqttsnet.thinglinks.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.mqttsnet.thinglinks.designsystem.generated.DarkColors
import com.mqttsnet.thinglinks.designsystem.generated.LightColors
import kotlin.test.Test
import kotlin.test.assertTrue

/** 文字和背景的对比度至少 4.5，直接按设计变量算 */
class ContrastTest {
    @Test
    fun textIsReadable() = listOf("浅色" to LightColors, "深色" to DarkColors).forEach { (mode, colors) ->
        with(colors) {
            val surfaces = listOf(surfacePage, surfaceCard, surfaceInset)
            check("$mode 主要文字", textPrimary, surfaces + brandSoft + warnSoft)
            check("$mode 次要文字", textSecondary, surfaces + brandSoft + warnSoft)
            check("$mode 占位文字", textTertiary, surfaces)
            check("$mode 主色文字", brand, surfaces + brandSoft)
            check("$mode 主要按钮", brandOn, listOf(brandFill))
            check("$mode 正常", okText, listOf(okSoft))
            check("$mode 注意", warnText, listOf(warnSoft))
            check("$mode 危险", dangerText, listOf(dangerSoft, surfaceCard))
            val hero = heroColors(this)
            check("$mode 重点卡", hero.textPrimary, listOf(heroStart, heroEnd, hero.brandSoft.compositeOver(heroStart)))
            check("$mode 重点卡里的按钮", hero.brandOn, listOf(hero.brandFill))
        }
    }

    private fun check(name: String, text: Color, backgrounds: List<Color>) = backgrounds.forEach { background ->
        val (dark, light) = listOf(text.luminance(), background.luminance()).sorted()
        val ratio = (light + 0.05f) / (dark + 0.05f)
        assertTrue(ratio >= 4.5f, "$name 的对比度只有 $ratio")
    }
}
