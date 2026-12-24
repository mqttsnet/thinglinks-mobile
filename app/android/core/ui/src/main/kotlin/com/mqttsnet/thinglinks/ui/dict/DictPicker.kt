package com.mqttsnet.thinglinks.ui.dict

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLOption
import com.mqttsnet.thinglinks.designsystem.component.TLSegmented
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.ChoiceRow
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.currentLanguage

/**
 * 从字典里选一项，放在卡片里占一行。4 项以内直接列出来，更多时点开再选
 *
 * @param selected 现在的值，还没有选时为 null
 */
@Composable
fun DictPicker(title: String, type: String, selected: String?, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val loader = LocalDicts.current.loader(type)
    LoadStateContent(dictState(type), loader::load, loading = { TLSkeleton(TLSkeletonShape.Text, Modifier.padding(TLSize.space4), rows = 2) }) { items ->
        val language = currentLanguage.code
        val options = items.choices(selected).map { TLOption<String?>(it.key, it.text(language), it.enabled) }
        val select = { key: String? -> if (key != null) onSelect(key) }
        if (options.size in 1..4) {
            Column(modifier.padding(horizontal = TLSize.space4, vertical = TLSize.space3), Arrangement.spacedBy(TLSize.space2)) {
                // 读屏时由下面的选项读出标题，这里不重复
                Text(title, Modifier.clearAndSetSemantics {}, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                TLSegmented(title, options, selected, select)
            }
        } else {
            ChoiceRow(title, options, selected, select, modifier)
        }
    }
}

@Composable
private fun Samples() = PreviewDicts {
    TLCard {
        var level by remember { mutableStateOf("1") }
        var retired by remember { mutableStateOf("0") }
        var way by remember { mutableStateOf<String?>(null) }
        DictPicker("等级", "level", level, { level = it })
        DictPicker("正在用的已经停用", "level", retired, { retired = it })
        DictPicker("处理方式", "many", way, { way = it })
        DictPicker("取不到字典", "none", way, {})
    }
}

@Preview
@Composable
private fun DictPickerPreview() = TLTheme { Samples() }

@Preview(locale = "en")
@Composable
private fun DictPickerEnglishPreview() = TLTheme { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun DictPickerDarkPreview() = TLTheme(dark = true) { Samples() }
