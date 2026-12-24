package com.mqttsnet.thinglinks.panel.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.panel.PanelContext

/** 给下面的组件分组，也可以写注意事项。没有卡片底色 */
@Composable
fun TLPanelSection(context: PanelContext) =
    Column(Modifier.fillMaxWidth().padding(start = TLSize.space1, end = TLSize.space1, top = TLSize.space2), Arrangement.spacedBy(TLSize.space1)) {
        val colors = TLTheme.colors
        context.item.title?.let { Text(it, Modifier.semantics { heading() }, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium) }
        context.item.options["note"]?.let { Text(it, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall) }
    }
