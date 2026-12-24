package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 从一列选项里选一个，选项多或者文字长时用。4 项以内、文字又短的用 [TLSegmented]
 *
 * @param label 只给读屏用
 */
@Composable
fun <T> TLOptionList(label: String, options: List<TLOption<T>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Column(modifier.fillMaxWidth().selectableGroup().semantics { contentDescription = label }) {
        options.forEach { option ->
            val chosen = option.value == selected
            val available = enabled && option.enabled
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(chosen, available, Role.RadioButton) { onSelect(option.value) }
                    // 现在的值不能再选时，也要看得清
                    .alpha(if (available || (chosen && enabled)) 1f else 0.4f)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = TLSize.space4, vertical = TLSize.space2),
                Arrangement.spacedBy(TLSize.space2),
                Alignment.CenterVertically,
            ) {
                val color = TLTheme.colors.run { if (chosen) brand else textPrimary }
                Text(option.text, Modifier.weight(1f), color, fontWeight = if (chosen) FontWeight.SemiBold else null, style = MaterialTheme.typography.bodyLarge)
                if (chosen) Icon(painterResource(TLIcons.Check), contentDescription = null, tint = color)
            }
        }
    }

@Composable
private fun Samples() = TLCard {
    var room by remember { mutableStateOf<Int?>(1) }
    val rooms = listOf(TLOption(null, "不分配"), TLOption(1, "一号温室"), TLOption(2, "名称很长的二号温室和育苗大棚"), TLOption(3, "已经停用的房间", enabled = false))
    TLOptionList("房间", rooms, room, { room = it })
}

@Preview
@Composable
private fun TLOptionListPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLOptionListDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLOptionListLargePreview() = TLTheme { Samples() }
