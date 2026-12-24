package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

data class TLOption<T>(val value: T, val text: String)

/**
 * 几个选项里选一个，最多 4 项，再多用列表。一行放不下时改成竖排
 *
 * @param label 只给读屏用
 */
@Composable
fun <T> TLSegmented(label: String, options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val group = modifier.fillMaxWidth().selectableGroup().semantics { contentDescription = label }
    // 每一格一样宽，按最长的文字算。左右留白加选中时的对勾
    val layouts = listOf<@Composable () -> Unit>({ SegmentRow(options, selected, onSelect, enabled) }, { SegmentColumn(options, selected, onSelect, enabled) })
    Layout(layouts, group) { (row, column), constraints ->
        val widest = options.maxOfOrNull { measurer.measure(it.text, style, maxLines = 1).size.width } ?: 0
        val fits = (widest + 52.dp.roundToPx()) * options.size <= constraints.maxWidth
        val shown = (if (fits) row else column).map { it.measure(constraints) }
        layout(shown.maxOfOrNull { it.width } ?: 0, shown.maxOfOrNull { it.height } ?: 0) { shown.forEach { it.place(0, 0) } }
    }
}

@Composable
private fun <T> SegmentRow(options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, enabled: Boolean) {
    val colors = TLTheme.colors
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                option.value == selected,
                { onSelect(option.value) },
                SegmentedButtonDefaults.itemShape(index, options.size, RoundedCornerShape(TLSize.radiusM)),
                Modifier.heightIn(min = 48.dp),
                enabled,
                SegmentedButtonDefaults.colors(activeContainerColor = colors.brandSoft, activeContentColor = colors.brand, inactiveContainerColor = colors.surfaceCard),
            ) { Text(option.text, maxLines = 1) }
        }
    }
}

@Composable
private fun <T> SegmentColumn(options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, enabled: Boolean) {
    val colors = TLTheme.colors
    Column(Modifier.alpha(if (enabled) 1f else 0.4f).clip(RoundedCornerShape(TLSize.radiusM)).background(colors.surfaceInset)) {
        options.forEach { option ->
            val chosen = option.value == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(chosen, enabled, Role.RadioButton) { onSelect(option.value) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = TLSize.space4, vertical = TLSize.space2),
                Arrangement.spacedBy(TLSize.space2),
                Alignment.CenterVertically,
            ) {
                val color = if (chosen) colors.brand else colors.textPrimary
                Text(option.text, Modifier.weight(1f), color, fontWeight = if (chosen) FontWeight.SemiBold else null, style = MaterialTheme.typography.bodyLarge)
                if (chosen) Icon(painterResource(TLIcons.Check), contentDescription = null, tint = color)
            }
        }
    }
}

@Composable
private fun Samples() = TLCard {
    var minutes by remember { mutableStateOf(30) }
    var mode by remember { mutableStateOf(0) }
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space4)) {
        TLSegmented("有效期", listOf(TLOption(30, "30 分钟"), TLOption(120, "2 小时"), TLOption(1440, "24 小时")), minutes, { minutes = it })
        TLSegmented("放不下时竖排", listOf(TLOption(0, "按设定的时间自动开关"), TLOption(1, "跟随光照强度调节"), TLOption(2, "手动控制")), mode, { mode = it })
        TLSegmented("不可用", listOf(TLOption(30, "成员"), TLOption(120, "管理员")), 30, {}, enabled = false)
    }
}

@Preview
@Composable
private fun TLSegmentedPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLSegmentedDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLSegmentedLargePreview() = TLTheme { Samples() }
