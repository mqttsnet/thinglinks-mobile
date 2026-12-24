package com.mqttsnet.thinglinks.ui

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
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

/** 不在页面里、要一直显示的提示用它，例如换企业会重建所有页面 */
@Composable
fun NoticeHost(notice: Notice, modifier: Modifier = Modifier) = SnackbarHost(notice.host, modifier)

/**
 * @param submission 传入后自动显示它的失败提示
 * @param done 某个操作成功后要显示的提示，不用提示时返回 null
 */
@Composable
fun rememberNotice(submission: Submission? = null, done: (key: Any) -> String? = { null }): Notice {
    val scope = rememberCoroutineScope()
    val notice = remember(scope) { Notice(scope) }
    val latest by rememberUpdatedState(done)
    LaunchedEffect(notice, submission) { submission?.errors?.collect(notice::show) }
    LaunchedEffect(notice, submission) { submission?.completed?.collect { key -> latest(key)?.let(notice::show) } }
    return notice
}
