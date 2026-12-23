package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 名称和值成对的一行。值可能很长，所以放在名称下面 */
@Composable
internal fun InfoRow(label: String, value: String, trailing: @Composable () -> Unit = {}) = Row(
    Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = TLSize.space4, vertical = TLSize.space2),
    Arrangement.spacedBy(TLSize.space2),
    Alignment.CenterVertically,
) {
    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
        Text(label, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        Text(value, color = TLTheme.colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
    }
    trailing()
}

@Preview
@Composable
private fun InfoRowPreview() = TLTheme { TLCard { InfoRow("产品", "温湿度传感器") } }
