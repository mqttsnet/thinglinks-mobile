package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

enum class TLTagTone { Neutral, Brand, Ok, Warn, Danger }

/** 角色、状态这类小标签 */
@Composable
fun TLTag(text: String, modifier: Modifier = Modifier, tone: TLTagTone = TLTagTone.Neutral) {
    val colors = TLTheme.colors
    val card = LocalCardTone.current
    val (container, content) = when {
        // 重点卡里的 brandFill 是白色，brandOn 是深青绿
        card == TLCardTone.Hero -> colors.brandFill to colors.brandOn
        tone == TLTagTone.Brand -> (if (card == TLCardTone.Tint) colors.surfaceCard else colors.brandSoft) to colors.brand
        tone == TLTagTone.Ok -> colors.okSoft to colors.okText
        tone == TLTagTone.Warn -> (if (card == TLCardTone.Warn) colors.surfaceCard else colors.warnSoft) to colors.warnText
        tone == TLTagTone.Danger -> colors.dangerSoft to colors.dangerText
        else -> colors.surfaceInset to colors.textSecondary
    }
    Text(
        text,
        modifier.background(container, CircleShape).padding(horizontal = TLSize.space2, vertical = 3.dp),
        color = content,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Preview
@Composable
private fun TLTagPreview() = TLTheme {
    TLCard {
        Row(Modifier.padding(TLSize.space4), horizontalArrangement = Arrangement.spacedBy(TLSize.space2)) {
            TLTag("成员")
            TLTag("所有者", tone = TLTagTone.Brand)
            TLTag("管理员", tone = TLTagTone.Ok)
            TLTag("已停用", tone = TLTagTone.Warn)
            TLTag("严重", tone = TLTagTone.Danger)
        }
    }
}
