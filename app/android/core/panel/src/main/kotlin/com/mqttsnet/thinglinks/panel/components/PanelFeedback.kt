package com.mqttsnet.thinglinks.panel.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.panel.CommandState
import com.mqttsnet.thinglinks.strings.R

/** 命令的进展，成功后不显示 */
@Composable
internal fun PanelFeedback(state: CommandState?) {
    val colors = TLTheme.colors
    val (text, color) = when (state) {
        CommandState.Waiting -> R.string.panel_command_waiting to colors.textSecondary
        CommandState.Failed -> R.string.panel_command_failed to colors.dangerText
        CommandState.Timeout -> R.string.panel_command_timeout to colors.warnText
        CommandState.Success, null -> return
    }
    Text(stringResource(text), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = color, style = MaterialTheme.typography.bodySmall)
}

@Preview
@Composable
private fun PanelFeedbackPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) { CommandState.entries.forEach { PanelFeedback(it) } }
}
