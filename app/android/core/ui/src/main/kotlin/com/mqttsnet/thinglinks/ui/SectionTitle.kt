package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 一组内容的标题。[action] 是右侧的操作，用 [TextAction] */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) = Row(
    modifier.fillMaxWidth().padding(horizontal = TLSize.space1),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(text, Modifier.weight(1f).semantics { heading() }, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.labelLarge)
    action()
}

@Preview(showBackground = true)
@Composable
private fun SectionTitlePreview() = TLTheme { SectionTitle("常用设备") { TextAction("编辑", {}) } }
