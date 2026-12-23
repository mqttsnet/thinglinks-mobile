package com.mqttsnet.thinglinks.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLCardTone
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 说明和要注意的事：图标加一两句话，[actions] 放接下来能做什么 */
@Composable
fun TipCard(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    @DrawableRes icon: Int = TLIcons.Info,
    warn: Boolean = false,
    actions: @Composable ColumnScope.() -> Unit = {},
) = TLCard(modifier, if (warn) TLCardTone.Warn else TLCardTone.Tint) {
    val colors = TLTheme.colors
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3)) {
            Icon(painterResource(icon), contentDescription = null, tint = if (warn) colors.warnText else colors.brand)
            Column(Modifier.weight(1f), Arrangement.spacedBy(TLSize.space1)) {
                if (title != null) Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
        actions()
    }
}

@Preview
@Composable
private fun TipCardPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        TipCard("把常看的设备放到这里", icon = TLIcons.Star) { TLButton("选择设备", {}) }
        TipCard("请联系企业管理员", title = "还没有开通 App 功能", icon = TLIcons.Lock, warn = true)
    }
}
