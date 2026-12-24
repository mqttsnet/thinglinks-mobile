package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.coroutineScope
import com.mqttsnet.thinglinks.core.network.ApiErrorKind
import com.mqttsnet.thinglinks.core.network.NetworkMonitor
import com.mqttsnet.thinglinks.core.network.recovered
import kotlinx.coroutines.launch

/** 由根页面提供，预览里没有 */
val LocalNetworkMonitor = staticCompositionLocalOf<NetworkMonitor?> { null }

/**
 * 加载页面数据：进入页面、回到前台、断网恢复时各加载一次。看不到的页面不加载
 *
 * @param key 变了就重新加载，例如权限或身份
 */
@Composable
fun ReloadEffect(key: Any? = null, load: () -> Unit) {
    val network = LocalNetworkMonitor.current
    val latest by rememberUpdatedState(load)
    LifecycleStartEffect(network, key) {
        latest()
        val recovery = network?.let { lifecycle.coroutineScope.launch { it.recovered().collect { latest() } } }
        onStopOrDispose { recovery?.cancel() }
    }
}

/** 只在进入时加载一次的页面用：断网恢复后再加载，不打断正在填写或查看的内容。[load] 里用 [recover] 判断要不要加载 */
@Composable
fun RecoverEffect(load: () -> Unit) {
    val network = LocalNetworkMonitor.current ?: return
    val latest by rememberUpdatedState(load)
    LifecycleStartEffect(network) {
        // 退到后台时恢复的，回来后也要加载
        if (network.online.value) latest()
        val recovery = lifecycle.coroutineScope.launch { network.recovered().collect { latest() } }
        onStopOrDispose { recovery.cancel() }
    }
}

/** 因为断网没有加载出来的，再加载一次 */
fun Loader<*>.recover() {
    if ((state.value as? LoadState.Failed)?.error?.kind == ApiErrorKind.OFFLINE) load()
}
