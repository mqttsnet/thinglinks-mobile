package com.mqttsnet.thinglinks.panel.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.panel.PanelSize
import com.mqttsnet.thinglinks.feature.panel.switchValues
import com.mqttsnet.thinglinks.panel.CommandState
import com.mqttsnet.thinglinks.panel.PanelContext
import com.mqttsnet.thinglinks.panel.R
import com.mqttsnet.thinglinks.panel.largeText

/** 开关。下发后先显示新的位置，失败或超时再弹回；成功后保持新的位置，直到设备上报 */
@Composable
fun TLPanelSwitch(context: PanelContext) = TLCard {
    val options = context.property()?.switchValues
    val state = context.state()
    // 已经下发、设备还没有上报新值时，显示下发的
    var target by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val unreported = state == CommandState.Waiting || state == CommandState.Success
    LaunchedEffect(unreported) { if (!unreported) target = null }
    // 没有数据，或者上报的不是这两个取值时为 null，这时仍然可以操作，第一次点是打开
    val on = target.takeIf { unreported } ?: options?.isOn(context.value())

    val title = MaterialTheme.typography.titleMedium
    val toggle = @Composable {
        PanelToggle(context.title, on, enabled = options != null && !context.readOnly && state != CommandState.Waiting) {
            target = it
            context.set(it)
        }
    }
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space2)) {
        // 半宽的卡片和大字号放不下一行
        if (context.item.size == PanelSize.SMALL || largeText) {
            PanelTitle(context, title)
            toggle()
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3), verticalAlignment = Alignment.CenterVertically) {
                PanelTitle(context, title, Modifier.weight(1f))
                toggle()
            }
        }
        if (on == null && state == null) {
            Text(stringResource(R.string.panel_no_value), color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        } else {
            PanelFeedback(state)
        }
    }
}

/** @param on 不知道是开还是关时为 null */
@Composable
private fun PanelToggle(title: String?, on: Boolean?, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val colors = TLTheme.colors
    val unknown = stringResource(R.string.panel_no_value)
    Switch(
        checked = on == true,
        onCheckedChange = onChange,
        modifier = Modifier.semantics {
            contentDescription = title.orEmpty()
            // 否则读屏会读成“关闭”
            if (on == null) stateDescription = unknown
        },
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = colors.brandFill,
            checkedThumbColor = colors.brandOn,
            uncheckedTrackColor = colors.surfaceTrack,
            uncheckedThumbColor = colors.textTertiary,
            uncheckedBorderColor = colors.textTertiary,
        ),
    )
}

private fun PanelContext.set(on: Boolean) {
    val property = property() ?: return
    val options = property.switchValues ?: return
    send(item.bind["value"] ?: return, mapOf(property.propertyCode to if (on) options.on else options.off))
}
