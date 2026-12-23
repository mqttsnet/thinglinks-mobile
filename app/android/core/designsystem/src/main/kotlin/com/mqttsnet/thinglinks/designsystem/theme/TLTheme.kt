package com.mqttsnet.thinglinks.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.mqttsnet.thinglinks.designsystem.generated.DarkColors
import com.mqttsnet.thinglinks.designsystem.generated.LightColors
import com.mqttsnet.thinglinks.designsystem.generated.TLColors

private val LocalTLColors = staticCompositionLocalOf { LightColors }

object TLTheme {
    val colors: TLColors
        @Composable @ReadOnlyComposable get() = LocalTLColors.current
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
    )
    CompositionLocalProvider(LocalTLColors provides colors) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
