package com.mqttsnet.thinglinks.panel.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.panel.PanelSize
import com.mqttsnet.thinglinks.panel.PanelContext
import com.mqttsnet.thinglinks.strings.R

/** 数值卡，显示任意一个属性的当前值 */
@Composable
fun TLPanelRead(context: PanelContext) = TLCard(Modifier.semantics(mergeDescendants = true) {}) {
    val colors = TLTheme.colors
    val typography = MaterialTheme.typography
    val value = context.value()
    val unit = context.property()?.unit?.ifBlank { null }
    val style = if (context.item.size == PanelSize.LARGE) typography.displaySmall else typography.headlineSmall
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space1)) {
        PanelTitle(context, typography.bodySmall, color = colors.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space1)) {
            Text(value ?: stringResource(R.string.panel_no_value), Modifier.weight(1f, fill = false).alignByBaseline(), if (value == null) colors.textTertiary else colors.textPrimary, style = style)
            if (value != null && unit != null) Text(unit, Modifier.alignByBaseline(), colors.textSecondary, style = typography.bodySmall)
        }
    }
}
