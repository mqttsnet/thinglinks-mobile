// 由 design/build.mjs 生成，不要手改
package com.mqttsnet.thinglinks.designsystem.generated

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TLColors(
    val brand: Color,
    val brandFill: Color,
    val brandSoft: Color,
    val brandOn: Color,
    val logo: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val accent: Color,
    val accentSoft: Color,
    val surfacePage: Color,
    val surfaceCard: Color,
    val surfaceInset: Color,
    val surfaceTrack: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val overlay: Color,
    val border: Color,
    val okText: Color,
    val okDot: Color,
    val okSoft: Color,
    val warnText: Color,
    val warnDot: Color,
    val warnSoft: Color,
    val dangerText: Color,
    val dangerDot: Color,
    val dangerSoft: Color,
    val mutedDot: Color,
    val illustrationMid: Color,
    val chartPrimary: Color,
    val chartSecondary: Color,
)

internal val LightColors = TLColors(
    brand = Color(0xFF007A6E),
    brandFill = Color(0xFF00857A),
    brandSoft = Color(0xFFE0F4F1),
    brandOn = Color(0xFFFFFFFF),
    logo = Color(0xFF0052D9),
    heroStart = Color(0xFF00857A),
    heroEnd = Color(0xFF00695F),
    accent = Color(0xFFFB9678),
    accentSoft = Color(0xFFFDEEE8),
    surfacePage = Color(0xFFF4F6F8),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceInset = Color(0xFFF4F6F8),
    surfaceTrack = Color(0xFFE5EAEF),
    textPrimary = Color(0xFF11142D),
    textSecondary = Color(0xFF5C6470),
    textTertiary = Color(0xFF737A86),
    overlay = Color(0xFF000000),
    border = Color(0xFFE5EAEF),
    okText = Color(0xFF1F7A2E),
    okDot = Color(0xFF2FB344),
    okSoft = Color(0xFFE8F7EA),
    warnText = Color(0xFF935200),
    warnDot = Color(0xFFFFAE1F),
    warnSoft = Color(0xFFFEF5E5),
    dangerText = Color(0xFFC92A25),
    dangerDot = Color(0xFFF94D4D),
    dangerSoft = Color(0xFFFDEDE8),
    mutedDot = Color(0xFFA5ADBB),
    illustrationMid = Color(0xFF86C5BF),
    chartPrimary = Color(0xFF0AA394),
    chartSecondary = Color(0xFFFB9678),
)

internal val DarkColors = TLColors(
    brand = Color(0xFF4FD1C2),
    brandFill = Color(0xFF00857A),
    brandSoft = Color(0xFF0F302C),
    brandOn = Color(0xFFFFFFFF),
    logo = Color(0xFF7AA9FF),
    heroStart = Color(0xFF0B6F66),
    heroEnd = Color(0xFF07463F),
    accent = Color(0xFFFB9678),
    accentSoft = Color(0xFF3A231B),
    surfacePage = Color(0xFF0A0C0F),
    surfaceCard = Color(0xFF161A1F),
    surfaceInset = Color(0xFF20252B),
    surfaceTrack = Color(0xFF2B3238),
    textPrimary = Color(0xFFF2F5F7),
    textSecondary = Color(0xFFA5AEB8),
    textTertiary = Color(0xFF78818C),
    overlay = Color(0xFF000000),
    border = Color(0xFF262C31),
    okText = Color(0xFF6FD07E),
    okDot = Color(0xFF3FBF55),
    okSoft = Color(0xFF14301A),
    warnText = Color(0xFFF5B553),
    warnDot = Color(0xFFEEA02A),
    warnSoft = Color(0xFF36270D),
    dangerText = Color(0xFFFF8680),
    dangerDot = Color(0xFFF0544D),
    dangerSoft = Color(0xFF3D1817),
    mutedDot = Color(0xFF667084),
    illustrationMid = Color(0xFF2F6F68),
    chartPrimary = Color(0xFF2FBFB0),
    chartSecondary = Color(0xFFFB9678),
)

object TLSize {
    val space1 = 4.dp
    val space2 = 8.dp
    val space3 = 12.dp
    val space4 = 16.dp
    val space5 = 20.dp
    val space6 = 24.dp
    val space8 = 32.dp
    val radiusS = 10.dp
    val radiusM = 14.dp
    val radiusL = 20.dp
    val radiusXl = 28.dp
}

/** 弹簧参数，与 iOS 的 response / dampingFraction 等价 */
object TLMotion {
    const val pageDamping = 1f
    const val pageStiffness = 273f
    const val sheetDamping = 1f
    const val sheetStiffness = 247f
    const val controlDamping = 1f
    const val controlStiffness = 439f
    const val bounceDamping = 0.82f
    const val bounceStiffness = 342f
}
