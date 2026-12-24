package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.R
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

private class SheetContent(val title: String, val footer: (@Composable () -> Unit)?, val content: @Composable ColumnScope.() -> Unit)

/**
 * 从底部弹出的页面：标题、可以滚动的内容、固定在底部的操作。
 * 下滑、点外面、按返回和点关闭都一样，有没保存的内容时先问
 *
 * @param onClose 用户要关闭，外面把 [visible] 改成 false
 * @param unsaved 有没保存的内容
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TLSheet(
    visible: Boolean,
    title: String,
    onClose: () -> Unit,
    unsaved: Boolean = false,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var asking by remember { mutableStateOf(false) }
    val blocked by rememberUpdatedState(visible && unsaved)
    val allow = remember {
        { target: SheetValue ->
            val ask = target == SheetValue.Hidden && blocked
            if (ask) asking = true
            !ask
        }
    }
    val state = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded), allow)
    var present by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) {
        if (!visible && present) state.hide()
        present = visible
    }
    // 收起的过程中外面可能已经清空了内容，继续显示原来的
    val shown = remember { arrayOfNulls<SheetContent>(1) }
    if (visible) shown[0] = SheetContent(title, footer, content)
    val sheet = shown[0]
    if (sheet == null || !(visible || present)) return

    ModalBottomSheet(onClose, sheetState = state, containerColor = TLTheme.colors.surfaceCard, contentColor = TLTheme.colors.textPrimary) {
        Row(Modifier.padding(start = TLSize.space4, end = TLSize.space1), verticalAlignment = Alignment.CenterVertically) {
            Text(sheet.title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            TLIconButton(TLIcons.Close, stringResource(R.string.common_close), { if (blocked) asking = true else onClose() })
        }
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = TLSize.space4, vertical = TLSize.space3),
            Arrangement.spacedBy(TLSize.space3),
            content = sheet.content,
        )
        sheet.footer?.let { Box(Modifier.padding(horizontal = TLSize.space4, vertical = TLSize.space3)) { it() } }
    }
    if (asking) {
        val leave = TLDialogAction(stringResource(R.string.common_leave), danger = true) {
            asking = false
            onClose()
        }
        TLDialog(stringResource(R.string.open_discard), listOf(leave), onCancel = { asking = false })
    }
}

@Composable
private fun Samples() {
    var visible by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("青禾示范园") }
    Box(Modifier.fillMaxSize(), Alignment.Center) { TLButton("修改空间", { visible = true }) }
    TLSheet(visible, "修改空间", { visible = false }, unsaved = name != "青禾示范园", footer = { TLButton("保存", { visible = false }, Modifier.fillMaxWidth()) }) {
        TLTextField("空间名称", name, { name = it })
    }
}

@Preview
@Composable
private fun TLSheetPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLSheetDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLSheetLargePreview() = TLTheme { Samples() }
