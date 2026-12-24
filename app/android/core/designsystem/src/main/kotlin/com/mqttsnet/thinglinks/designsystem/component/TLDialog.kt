package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.R
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 弹窗里的一个操作
 *
 * @property danger 删除、退出这类不能撤销的
 */
class TLDialogAction(val text: String, val danger: Boolean = false, val onClick: () -> Unit)

/**
 * 弹窗，用来确认和说明。一直显示到外面不再调用它，所以每个操作都要自己关掉弹窗
 *
 * @param actions 主要的放第一个，显示在最右边
 * @param onCancel 点取消、点弹窗外面、按返回都会调用。为 null 时没有取消，用来说明一件事，这时关掉等于点第一个操作
 */
@Composable
fun TLDialog(title: String, actions: List<TLDialogAction>, onCancel: (() -> Unit)?, message: String? = null, cancel: String = stringResource(R.string.common_cancel)) {
    AlertDialog(
        onDismissRequest = onCancel ?: actions.first().onClick,
        // 不包一层 Row，弹窗自己从右往左排，放不下时换行
        confirmButton = { actions.forEach { DialogButton(it.text, it.danger, it.onClick) } },
        dismissButton = onCancel?.let { { DialogButton(cancel, danger = false, it) } },
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = message?.let { { Column(Modifier.verticalScroll(rememberScrollState())) { Text(it) } } },
    )
}

@Composable
private fun DialogButton(text: String, danger: Boolean, onClick: () -> Unit) {
    val colors = TLTheme.colors
    TextButton(onClick, colors = ButtonDefaults.textButtonColors(contentColor = if (danger) colors.dangerText else colors.brand)) { Text(text) }
}

@Composable
private fun Samples() = TLDialog("删除“一号温室”？", listOf(TLDialogAction("删除", danger = true) {}), onCancel = {}, message = "里面的设备会变成未分配")

@Preview
@Composable
private fun TLDialogPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLDialogDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLDialogLargePreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLDialogActionsPreview() = TLTheme {
    TLDialog("发现新版本 1.2.0", listOf(TLDialogAction("去更新") {}, TLDialogAction("跳过这个版本") {}), onCancel = {}, message = "修复已知问题", cancel = "以后再说")
}

@Preview
@Composable
private fun TLDialogMessagePreview() = TLTheme { TLDialog("空间不存在，或者你已不是成员", listOf(TLDialogAction("确定") {}), onCancel = null) }
