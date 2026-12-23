package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

internal class ChoiceOption(val label: String, val selected: Boolean, val onSelect: () -> Unit)

/** 单选，选项少时使用 */
@Composable
internal fun Choice(options: List<ChoiceOption>) = SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
    options.forEachIndexed { index, option ->
        SegmentedButton(option.selected, option.onSelect, SegmentedButtonDefaults.itemShape(index, options.size)) { Text(option.label) }
    }
}
