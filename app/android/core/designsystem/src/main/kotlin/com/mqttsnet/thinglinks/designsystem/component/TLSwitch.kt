package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 开关。旁边要另外写文字
 *
 * @param label 只给读屏用
 * @param waiting 还没有结果，这时不能点，位置不变
 */
@Composable
fun TLSwitch(on: Boolean, label: String, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, waiting: Boolean = false) {
    val colors = TLTheme.colors
    Switch(
        checked = on,
        onCheckedChange = onChange,
        modifier = modifier.semantics { contentDescription = label },
        thumbContent = if (waiting) ({ CircularProgressIndicator(Modifier.size(SwitchDefaults.IconSize), color = if (on) colors.brandFill else colors.textPrimary, strokeWidth = 2.dp) }) else null,
        enabled = enabled && !waiting,
        colors = SwitchDefaults.colors(
            checkedTrackColor = colors.brandFill,
            checkedThumbColor = colors.brandOn,
            uncheckedTrackColor = colors.surfaceTrack,
            uncheckedThumbColor = colors.textTertiary,
            uncheckedBorderColor = colors.textTertiary,
            // 默认的在深色时分不出开和关
            disabledCheckedTrackColor = colors.brandFill.copy(alpha = 0.4f),
            disabledCheckedThumbColor = colors.brandOn.copy(alpha = 0.8f),
            disabledUncheckedTrackColor = colors.surfaceTrack.copy(alpha = 0.5f),
            disabledUncheckedThumbColor = colors.textTertiary.copy(alpha = 0.5f),
            disabledUncheckedBorderColor = colors.textTertiary.copy(alpha = 0.5f),
        ),
    )
}

@Composable
private fun Samples() = TLCard {
    Column {
        TLSwitch(on = true, "电源", {})
        TLSwitch(on = false, "电源", {})
        TLSwitch(on = true, "等待中", {}, waiting = true)
        TLSwitch(on = false, "等待中", {}, waiting = true)
        TLSwitch(on = true, "不可用", {}, enabled = false)
    }
}

@Preview
@Composable
private fun TLSwitchPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLSwitchDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLSwitchLargePreview() = TLTheme { Samples() }
