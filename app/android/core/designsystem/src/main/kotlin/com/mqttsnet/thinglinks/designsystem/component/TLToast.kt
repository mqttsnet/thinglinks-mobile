package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** 操作后的短提示。不挡住下面的操作。用 [TLToastState.show] 显示，不直接放进页面 */
@Composable
fun TLToast(text: String, modifier: Modifier = Modifier) {
    val colors = TLTheme.colors
    Box(modifier.fillMaxWidth().padding(horizontal = TLSize.space4, vertical = TLSize.space3), Alignment.Center) {
        Text(
            text,
            Modifier.background(colors.textPrimary, RoundedCornerShape(TLSize.radiusXl)).padding(horizontal = TLSize.space5, vertical = TLSize.space3),
            color = colors.surfaceCard,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

/** 新的提示直接替换旧的，显示几秒后自动消失 */
@Stable
class TLToastState internal constructor(private val scope: CoroutineScope) {
    internal val host = SnackbarHostState()

    fun show(text: String) {
        host.currentSnackbarData?.dismiss()
        scope.launch { host.showSnackbar(text) }
    }
}

@Composable
fun rememberToastState(): TLToastState {
    val scope = rememberCoroutineScope()
    return remember(scope) { TLToastState(scope) }
}

/** 提示显示在哪里。显示时长和读屏由系统的 [SnackbarHost] 处理 */
@Composable
fun TLToastHost(state: TLToastState, modifier: Modifier = Modifier) = SnackbarHost(state.host, modifier) { TLToast(it.visuals.message) }

@Composable
private fun Samples() = Column(Modifier.background(TLTheme.colors.surfacePage), Arrangement.spacedBy(TLSize.space3)) {
    TLToast("已复制")
    TLToast("你在“示例园区”的账号或这家企业已经停用，请联系企业管理员")
}

@Preview
@Composable
private fun TLToastPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLToastDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLToastLargePreview() = TLTheme { Samples() }
