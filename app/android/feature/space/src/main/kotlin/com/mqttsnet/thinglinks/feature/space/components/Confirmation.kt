package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.runtime.Composable
import com.mqttsnet.thinglinks.designsystem.component.TLDialog
import com.mqttsnet.thinglinks.designsystem.component.TLDialogAction

/** 等待二次确认的操作 */
internal class Confirmation(val message: String, val action: String, val danger: Boolean = true, val run: () -> Unit)

/** 有等待确认的操作时显示弹窗 */
@Composable
internal fun ConfirmationDialog(confirmation: Confirmation?, onDismiss: () -> Unit) {
    if (confirmation == null) return
    val action = TLDialogAction(confirmation.action, confirmation.danger) {
        onDismiss()
        confirmation.run()
    }
    TLDialog(confirmation.message, listOf(action), onCancel = onDismiss)
}
