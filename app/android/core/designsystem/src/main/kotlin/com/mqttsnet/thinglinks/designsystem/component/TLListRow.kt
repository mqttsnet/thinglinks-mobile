package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 列表里的一行
 *
 * @param onClick 传入后整行可以点击，并显示箭头
 * @param trailing 右侧的内容。太宽、标题被挤得放不下时，换到标题下面
 */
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
        TitleAndTrailing(Modifier.weight(1f), trailing) {
            Text(title, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) Text(detail, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
        if (onClick != null) {
            Icon(painterResource(TLIcons.ChevronRight), contentDescription = null, Modifier.size(16.dp), tint = colors.textTertiary)
        }
    }
}

/** 英文加最大字号时，状态和按钮可能占掉一大半，标题会被挤成一列字 */
@Composable
private fun TitleAndTrailing(modifier: Modifier, trailing: @Composable () -> Unit, title: @Composable ColumnScope.() -> Unit) {
    val slots = listOf<@Composable () -> Unit>(
        { Column(content = title) },
        { Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space3), verticalAlignment = Alignment.CenterVertically) { trailing() } },
    )
    Layout(slots, modifier) { (titles, trailings), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val width = constraints.maxWidth
        val end = trailings.first().measure(loose)
        val left = if (end.width == 0) width else width - end.width - TLSize.space3.roundToPx()
        val below = left < width * 0.45f && titles.first().maxIntrinsicWidth(constraints.maxHeight) > left
        val start = titles.first().measure(if (below) loose else loose.copy(maxWidth = left))
        val gap = TLSize.space1.roundToPx()
        val height = if (below) start.height + gap + end.height else maxOf(start.height, end.height)
        layout(width, height) {
            start.placeRelative(0, if (below) 0 else (height - start.height) / 2)
            if (below) end.placeRelative(0, start.height + gap) else end.placeRelative(width - end.width, (height - end.height) / 2)
        }
    }
}

@Composable
private fun Samples() = TLCard {
    TLListRow("客厅", detail = "3 台设备", onClick = {})
    TLListRow("主泵压力", detail = "压力变送器", onClick = {}, trailing = { TLTag("Never connected") })
    TLListRow("名称很长的二号温室和育苗大棚", trailing = { TLTag("管理员", tone = TLTagTone.Ok) })
}

@Preview
@Composable
private fun TLListRowPreview() = TLTheme { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLListRowLargePreview() = TLTheme(dark = true) { Samples() }
