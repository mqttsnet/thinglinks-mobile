package com.mqttsnet.thinglinks.panel.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.panel.PanelContext
import com.mqttsnet.thinglinks.strings.R

/** 组件的图标和名称。不认识的图标不显示 */
@Composable
internal fun PanelTitle(context: PanelContext, style: TextStyle, modifier: Modifier = Modifier, color: Color = LocalContentColor.current) {
    val icon = TLIcons.byName[context.item.icon]
    Row(modifier, Arrangement.spacedBy(TLSize.space2), Alignment.CenterVertically) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, Modifier.size(18.dp), tint = color)
        Text(context.title ?: stringResource(R.string.panel_no_value), color = color, style = style)
    }
}
