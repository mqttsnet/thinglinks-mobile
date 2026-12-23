package com.mqttsnet.thinglinks.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** 页面底部的短提示，新的提示直接替换旧的。交给 [ScreenScaffold] 显示 */
@Stable
class Notice internal constructor(private val scope: CoroutineScope) {
    internal val host = SnackbarHostState()

    fun show(message: String) {
        host.currentSnackbarData?.dismiss()
        scope.launch { host.showSnackbar(message) }
    }
}

/** @param submission 传入后自动显示它的失败提示 */
@Composable
fun rememberNotice(submission: Submission? = null): Notice {
    val scope = rememberCoroutineScope()
    val notice = remember(scope) { Notice(scope) }
    LaunchedEffect(notice, submission) { submission?.errors?.collect(notice::show) }
    return notice
}
