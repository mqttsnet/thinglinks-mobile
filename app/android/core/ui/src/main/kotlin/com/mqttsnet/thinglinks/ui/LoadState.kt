package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.designsystem.component.TLStateKind
import com.mqttsnet.thinglinks.designsystem.component.TLStateView

/** 页面数据的加载状态 */
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Loaded<T>(val value: T) : LoadState<T>
    data class Failed(val kind: TLStateKind, val message: String) : LoadState<Nothing>

    companion object {
        fun failure(error: ApiException) = Failed(
            when (error.kind) {
                ApiErrorKind.OFFLINE -> TLStateKind.Offline
                ApiErrorKind.SIGNED_OUT -> TLStateKind.SignedOut
                ApiErrorKind.FORBIDDEN -> TLStateKind.Forbidden
                ApiErrorKind.UNAVAILABLE, ApiErrorKind.BUSINESS -> TLStateKind.Error
            },
            error.message,
        )
    }
}

@Composable
fun <T> LoadStateContent(state: LoadState<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) = when (state) {
    LoadState.Loading -> TLStateView(TLStateKind.Loading)
    is LoadState.Failed -> TLStateView(state.kind, message = state.message, action = stringResource(R.string.common_retry), onAction = onRetry)
    is LoadState.Loaded -> content(state.value)
}
