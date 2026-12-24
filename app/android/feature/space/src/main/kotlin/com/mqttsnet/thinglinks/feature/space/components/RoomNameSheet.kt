package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLSheet
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.RoomNaming
import com.mqttsnet.thinglinks.ui.R as UiR

/**
 * 新建房间和重命名共用。提交时不关闭，失败的原因显示在输入框下面
 *
 * @param naming 为 null 时不显示
 */
@Composable
internal fun RoomNameSheet(naming: RoomNaming?, saving: Boolean, onChange: (RoomNaming?) -> Unit, onSave: () -> Unit) = TLSheet(
    visible = naming != null,
    title = stringResource(if (naming?.room == null) R.string.room_create else R.string.room_rename),
    onClose = { onChange(null) },
    unsaved = naming?.changed == true,
    footer = { TLButton(stringResource(UiR.string.common_save), onSave, Modifier.fillMaxWidth(), loading = saving) },
) {
    if (naming == null) return@TLSheet
    TLTextField(
        stringResource(R.string.room_name),
        naming.name,
        { onChange(naming.copy(name = it, missing = false, error = null)) },
        error = if (naming.missing) stringResource(R.string.room_name_required) else naming.error,
        maxLength = 50,
    )
}

@Preview
@Composable
private fun RoomNameSheetPreview() = TLTheme { RoomNameSheet(RoomNaming(room = null, name = "客厅", error = "已经有同名的房间"), saving = false, {}, {}) }
