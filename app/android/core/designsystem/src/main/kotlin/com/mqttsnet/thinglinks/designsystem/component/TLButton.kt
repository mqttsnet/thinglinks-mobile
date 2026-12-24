package com.mqttsnet.thinglinks.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLMotion
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

enum class TLButtonVariant { Primary, Secondary, Danger }

/** @param icon 文字前面的图标，加载中时换成进度 */
@Composable
fun TLButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: TLButtonVariant = TLButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes icon: Int? = null,
) {
    val colors = TLTheme.colors
    val (container, content) = when (variant) {
        TLButtonVariant.Primary -> colors.brandFill to colors.brandOn
        TLButtonVariant.Secondary -> colors.brandSoft to colors.brand
        TLButtonVariant.Danger -> colors.dangerSoft to colors.dangerText
    }
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    // 系统关闭动画时，Compose 会直接跳到终值
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(TLMotion.controlDamping, TLMotion.controlStiffness), label = "press")
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp).graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled && !loading,
        shape = RoundedCornerShape(TLSize.radiusM),
        colors = ButtonDefaults.buttonColors(container, content, container.copy(alpha = 0.4f), content.copy(alpha = 0.6f)),
        contentPadding = PaddingValues(horizontal = TLSize.space5),
        interactionSource = interactions,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space2), verticalAlignment = Alignment.CenterVertically) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(18.dp), color = content, strokeWidth = 2.dp)
            } else if (icon != null) {
                Icon(painterResource(icon), contentDescription = null, Modifier.size(18.dp))
            }
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview
@Composable
private fun TLButtonPreview() = TLTheme {
    Column {
        TLButton("保存", {})
        TLButton("取消", {}, variant = TLButtonVariant.Secondary)
        TLButton("删除", {}, variant = TLButtonVariant.Danger)
        TLButton("保存中", {}, loading = true)
        TLButton("不可用", {}, enabled = false)
        TLButton("带图标", {}, icon = TLIcons.Lock)
    }
}
