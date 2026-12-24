package com.mqttsnet.thinglinks.feature.space.components

import android.content.ClipData
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.ui.R as UiR
import kotlinx.coroutines.launch

/** 复制文字，并提示已复制 */
@Composable
internal fun rememberCopy(toast: TLToastState): (label: String, text: String) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val copied = stringResource(UiR.string.common_copied)
    return { label, text ->
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, text)))
            // 安卓 13 起由系统提示已复制
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) toast.show(copied)
        }
    }
}
