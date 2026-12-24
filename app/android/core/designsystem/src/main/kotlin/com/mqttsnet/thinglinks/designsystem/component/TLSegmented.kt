package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** @property enabled 不能选的也可以列出来，用来说明现在是什么 */
data class TLOption<out T>(val value: T, val text: String, val enabled: Boolean = true)

/**
 * 几个选项里选一个，最多 4 项，再多用 [TLOptionList]。一行放不下时改成竖排
 *
 * @param label 只给读屏用
 */
@Composable
fun <T> TLSegmented(label: String, options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    // 每一格一样宽，按最长的文字算。左右留白加选中时的对勾
    val layouts = listOf<@Composable () -> Unit>(
        { SegmentRow(label, options, selected, onSelect, enabled) },
        { TLOptionList(label, options, selected, onSelect, Modifier.clip(RoundedCornerShape(TLSize.radiusM)).background(TLTheme.colors.surfaceInset), enabled) },
    )
    Layout(layouts, modifier.fillMaxWidth()) { (row, column), constraints ->
        val widest = options.maxOfOrNull { measurer.measure(it.text, style, maxLines = 1).size.width } ?: 0
        val fits = (widest + 52.dp.roundToPx()) * options.size <= constraints.maxWidth
        val shown = (if (fits) row else column).map { it.measure(constraints) }
        layout(shown.maxOfOrNull { it.width } ?: 0, shown.maxOfOrNull { it.height } ?: 0) { shown.forEach { it.place(0, 0) } }
    }
}

@Composable
private fun <T> SegmentRow(label: String, options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, enabled: Boolean) {
    val colors = TLTheme.colors
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().semantics { contentDescription = label }) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                option.value == selected,
                { onSelect(option.value) },
                SegmentedButtonDefaults.itemShape(index, options.size, RoundedCornerShape(TLSize.radiusM)),
                Modifier.heightIn(min = 48.dp),
                enabled && option.enabled,
                SegmentedButtonDefaults.colors(activeContainerColor = colors.brandSoft, activeContentColor = colors.brand, inactiveContainerColor = colors.surfaceCard),
            ) { Text(option.text, maxLines = 1) }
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
        TLSegmented("现在的已经停用", listOf(TLOption(1, "自动"), TLOption(2, "手动"), TLOption(3, "旧模式", enabled = false)), 3, {})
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
