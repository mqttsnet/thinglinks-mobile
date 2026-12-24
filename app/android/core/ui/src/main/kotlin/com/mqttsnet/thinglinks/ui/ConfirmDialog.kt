package com.mqttsnet.thinglinks.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 二次确认。[action] 写明要做的事，例如“删除空间”
 *
 * @param onDismiss 关掉弹窗，确认时也会调用
 * @param onCancel 用户选了取消，或者点弹窗外面关掉
 */
@Composable
fun ConfirmDialog(message: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit, danger: Boolean = false, onCancel: () -> Unit = onDismiss) {
    val colors = TLTheme.colors
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onConfirm()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = if (danger) colors.dangerText else colors.brand),
            ) { Text(action) }
        },
        dismissButton = {
            TextButton(onCancel, colors = ButtonDefaults.textButtonColors(contentColor = colors.brand)) { Text(stringResource(R.string.common_cancel)) }
        },
        text = { Text(message) },
    )
}

@Preview
@Composable
private fun ConfirmDialogPreview() = TLTheme { ConfirmDialog("删除后不能恢复，确定删除？", "删除空间", {}, {}, danger = true) }
