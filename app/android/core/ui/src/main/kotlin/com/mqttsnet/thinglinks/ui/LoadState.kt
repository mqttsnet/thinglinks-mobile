package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView
import com.mqttsnet.thinglinks.strings.R

/** 页面数据的加载状态 */
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Loaded<T>(val value: T) : LoadState<T>
    data class Failed(val error: ApiException) : LoadState<Nothing> {
        val kind
            get() = when (error.kind) {
                ApiErrorKind.OFFLINE -> TLStateKind.Offline
                ApiErrorKind.SIGNED_OUT -> TLStateKind.SignedOut
                ApiErrorKind.FORBIDDEN -> TLStateKind.Forbidden
                ApiErrorKind.UNAVAILABLE, ApiErrorKind.BUSINESS -> TLStateKind.Error
            }
    }
}

/** @param loading 首次加载时的占位，默认是几张卡片 */
@Composable
fun <T> LoadStateContent(state: LoadState<T>, onRetry: () -> Unit, loading: @Composable () -> Unit = { TLSkeleton(TLSkeletonShape.Card) }, content: @Composable (T) -> Unit) = when (state) {
    LoadState.Loading -> loading()
    is LoadState.Failed -> TLStateView(state.kind, message = state.error.message, action = stringResource(R.string.common_retry), onAction = onRetry)
    is LoadState.Loaded -> content(state.value)
}
