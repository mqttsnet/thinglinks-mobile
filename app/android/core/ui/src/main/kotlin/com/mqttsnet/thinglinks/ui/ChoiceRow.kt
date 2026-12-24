package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLOption
import com.mqttsnet.thinglinks.designsystem.component.TLOptionList
import com.mqttsnet.thinglinks.designsystem.component.TLSheet
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R

/** 点开再选的一行：标题下面是现在的值，选项从底部弹出。没有选项时不能点 */
@Composable
fun <T> ChoiceRow(title: String, options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier, leading: @Composable () -> Unit = {}) {
    var choosing by rememberSaveable { mutableStateOf(false) }
    val current = options.find { it.value == selected }?.text ?: stringResource(R.string.common_choose)
    val open = { choosing = true }
    TLListRow(title, modifier, detail = current, onClick = open.takeIf { options.isNotEmpty() }, leading = leading)
    TLSheet(choosing, title, { choosing = false }) {
        val choose = { value: T ->
            choosing = false
            onSelect(value)
        }
        TLOptionList(title, options, selected, choose)
    }
}

@Composable
private fun Samples() = TLCard {
    val options = listOf(TLOption(1, "现场检查"), TLOption(2, "更换电池"), TLOption(3, "远程重启", enabled = false))
    var way by remember { mutableStateOf(1) }
    ChoiceRow("处理方式", options, way, { way = it }, leading = { IconBadge(TLIcons.Settings) })
    ChoiceRow("现在的值不能再选", options, 3, {})
    ChoiceRow("还没有选", options, 0, {})
    ChoiceRow("没有选项", emptyList(), 0, {})
}

@Preview
@Composable
private fun ChoiceRowPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun ChoiceRowDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun ChoiceRowLargePreview() = TLTheme { Samples() }
