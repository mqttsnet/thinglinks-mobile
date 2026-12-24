package com.mqttsnet.thinglinks.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mqttsnet.thinglinks.designsystem.generated.DarkColors
import com.mqttsnet.thinglinks.designsystem.generated.LightColors
import com.mqttsnet.thinglinks.designsystem.generated.TLColors

private val LocalTLColors = staticCompositionLocalOf { LightColors }
private val LocalDark = staticCompositionLocalOf { false }

/** 字号见 design/README.md。大字只留给读数，页面标题不超过 20 */
private val Type = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 40.sp),
        titleLarge = titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 27.sp),
        titleMedium = titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp, letterSpacing = 0.sp),
        labelLarge = labelLarge.copy(fontSize = 15.sp, lineHeight = 21.sp),
        bodySmall = bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp, letterSpacing = 0.sp),
    )
}

object TLTheme {
    val colors: TLColors
        @Composable @ReadOnlyComposable
        get() = LocalTLColors.current
    val dark: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalDark.current
}

@Composable
fun TLTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) DarkColors else LightColors
    // Material 组件也用同一套颜色，不使用系统壁纸取色，保证三端一致
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = colors.brandFill,
        onPrimary = colors.brandOn,
        secondaryContainer = colors.brandSoft,
        onSecondaryContainer = colors.brand,
        background = colors.surfacePage,
        onBackground = colors.textPrimary,
        surface = colors.surfacePage,
        onSurface = colors.textPrimary,
        onSurfaceVariant = colors.textSecondary,
        surfaceContainer = colors.surfaceCard,
        surfaceContainerHigh = colors.surfaceCard,
        inverseSurface = colors.textPrimary,
        inverseOnSurface = colors.surfaceCard,
        outline = colors.textTertiary,
        outlineVariant = colors.border,
        error = colors.dangerText,
        scrim = colors.overlay,
    )
    CompositionLocalProvider(LocalTLColors provides colors, LocalDark provides dark) {
        MaterialTheme(colorScheme = scheme, typography = Type, content = content)
    }
}

/** 重点卡里的配色：文字和图标变白，按钮反过来用白底。里面的组件不用知道自己在重点卡里 */
internal fun heroColors(colors: TLColors) = colors.copy(
    brand = colors.brandOn,
    brandFill = colors.brandOn,
    brandOn = colors.heroEnd,
    // 底色要压暗，变亮时上面的白字看不清
    brandSoft = Color.Black.copy(alpha = 0.14f),
    surfaceTrack = colors.brandOn.copy(alpha = 0.16f),
    textPrimary = colors.brandOn,
    textSecondary = colors.brandOn,
    textTertiary = colors.brandOn,
)

@Composable
internal fun HeroColors(content: @Composable () -> Unit) {
    val colors = TLTheme.colors
    val hero = remember(colors) { heroColors(colors) }
    CompositionLocalProvider(LocalTLColors provides hero, LocalContentColor provides colors.brandOn, content = content)
}
