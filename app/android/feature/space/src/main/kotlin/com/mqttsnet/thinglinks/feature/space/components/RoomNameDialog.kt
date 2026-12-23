package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.RoomNaming
import com.mqttsnet.thinglinks.ui.R as UiR

/** 新建房间和重命名共用。提交时不关闭，失败的原因显示在输入框下面 */
@Composable
internal fun RoomNameDialog(naming: RoomNaming, saving: Boolean, onChange: (RoomNaming?) -> Unit, onSave: () -> Unit) {
    val colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.brand)
    AlertDialog(
        onDismissRequest = { if (!saving) onChange(null) },
        confirmButton = { TextButton(onSave, enabled = !saving, colors = colors) { Text(stringResource(UiR.string.common_save)) } },
        dismissButton = { TextButton({ onChange(null) }, enabled = !saving, colors = colors) { Text(stringResource(UiR.string.common_cancel)) } },
        title = { Text(stringResource(if (naming.room == null) R.string.room_create else R.string.room_rename), style = MaterialTheme.typography.titleLarge) },
        text = {
            TLTextField(
                stringResource(R.string.room_name),
                naming.name,
                { onChange(naming.copy(name = it, missing = false, error = null)) },
                error = if (naming.missing) stringResource(R.string.room_name_required) else naming.error,
                maxLength = 50,
            )
        },
    )
}

@Preview
@Composable
private fun RoomNameDialogPreview() = TLTheme { RoomNameDialog(RoomNaming(room = null, name = "客厅", error = "已经有同名的房间"), saving = false, {}, {}) }
