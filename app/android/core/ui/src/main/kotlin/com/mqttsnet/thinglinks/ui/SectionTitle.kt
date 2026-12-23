package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 一组内容的标题。[action] 是右侧的文字按钮，传 null 时不显示 */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) = Row(
    modifier.fillMaxWidth().heightIn(min = if (action == null) 0.dp else 48.dp).padding(horizontal = TLSize.space1),
    verticalAlignment = Alignment.CenterVertically,
) {
    val colors = TLTheme.colors
    Text(text, Modifier.weight(1f).semantics { heading() }, color = colors.textSecondary, style = MaterialTheme.typography.labelLarge)
    if (action != null) {
        TextButton(onAction, colors = ButtonDefaults.textButtonColors(contentColor = colors.brand)) { Text(action) }
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionTitlePreview() = TLTheme { SectionTitle("常用设备", action = "编辑") }
