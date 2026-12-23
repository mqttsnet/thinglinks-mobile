package com.mqttsnet.thinglinks.feature.space

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.R as UiR

/** 提交时发现空间没了，由 [SpaceGoneDialog] 说明；身份变了就重新加载，提示照常显示 */
internal fun Loader<*>.handleSpaceError(error: ApiException): Boolean {
    when (error.spaceError) {
        SpaceError.GONE -> fail(error)
        SpaceError.ROLE -> load()
        null -> Unit
    }
    return error.spaceError == SpaceError.GONE
}

/** 空间不存在或我已不是成员：说明原因，再回到空间列表 */
@Composable
internal fun SpaceGoneDialog(state: LoadState<*>, onClosed: () -> Unit) {
    val error = (state as? LoadState.Failed)?.error?.takeIf { it.spaceError == SpaceError.GONE } ?: return
    AlertDialog(
        onDismissRequest = onClosed,
        confirmButton = {
            TextButton(onClosed, colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.brand)) { Text(stringResource(UiR.string.common_confirm)) }
        },
        text = { Text(error.message) },
    )
}
