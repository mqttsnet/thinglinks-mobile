package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** @param onClick 传入后整行可以点击，并显示箭头 */
@Composable
fun TLListRow(
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    onClick: (() -> Unit)? = null,
    leading: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {},
) {
    val colors = TLTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .heightIn(min = 56.dp)
            .padding(horizontal = TLSize.space4, vertical = TLSize.space3),
        horizontalArrangement = Arrangement.spacedBy(TLSize.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) Text(detail, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
        trailing()
        if (onClick != null) {
            Icon(painterResource(TLIcons.ChevronRight), contentDescription = null, Modifier.size(16.dp), tint = colors.textTertiary)
        }
    }
}

@Preview
@Composable
private fun TLListRowPreview() = TLTheme { TLCard { TLListRow("客厅", detail = "3 台设备", onClick = {}) } }
