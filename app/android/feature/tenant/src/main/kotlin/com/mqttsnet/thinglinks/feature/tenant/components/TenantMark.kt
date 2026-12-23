package com.mqttsnet.thinglinks.feature.tenant.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.initial
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 企业的首字方块，人的头像是圆的，两者好区分。名称写在旁边，读屏时跳过 */
@Composable
internal fun TenantMark(name: String) {
    val colors = TLTheme.colors
    Box(
        Modifier.size(44.dp).background(colors.brandSoft, RoundedCornerShape(TLSize.radiusM)).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // 方块大小固定，字不跟随系统字号
        val fontSize = with(LocalDensity.current) { 18.dp.toSp() }
        Text(name.initial(), color = colors.brand, fontSize = fontSize, lineHeight = fontSize, fontWeight = FontWeight.SemiBold)
    }
}

@Preview
@Composable
private fun TenantMarkPreview() = TLTheme { TenantMark("示例企业") }
