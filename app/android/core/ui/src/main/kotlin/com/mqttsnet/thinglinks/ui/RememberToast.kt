package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState

/** 当前页面的短提示，由 [ScreenScaffold] 和 [ListScaffold] 提供 */
val LocalToast = staticCompositionLocalOf<TLToastState?> { null }

/**
 * 页面底部的短提示，交给 [ScreenScaffold] 显示
 *
 * @param submission 自动显示它的失败提示
 * @param done 某个操作成功后要显示的提示，不用提示时返回 null
 */
@Composable
fun rememberToast(submission: Submission, done: (key: Any) -> String? = { null }): TLToastState {
    val toast = rememberToastState()
    val latest by rememberUpdatedState(done)
    LaunchedEffect(toast, submission) { submission.errors.collect(toast::show) }
    LaunchedEffect(toast, submission) { submission.completed.collect { key -> latest(key)?.let(toast::show) } }
    return toast
}
