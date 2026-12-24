package com.mqttsnet.thinglinks.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.feature.auth.SignInScreen
import com.mqttsnet.thinglinks.feature.auth.SignInViewModel
import com.mqttsnet.thinglinks.feature.version.UpdateAdvice
import com.mqttsnet.thinglinks.ui.LocalCapabilities
import com.mqttsnet.thinglinks.ui.LocalNetworkMonitor
import com.mqttsnet.thinglinks.ui.LocalUnsavedChanges

@Composable
fun RootScreen(app: ThingLinksApplication) {
    val consented by app.startup.consented.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // 同意之前不创建共享逻辑，也不发请求
        if (consented) ConsentedScreen(app) else PrivacyScreen(BuildConfig.TERMS_URL, BuildConfig.PRIVACY_URL, app.startup::agree)
    }
}

@Composable
private fun ConsentedScreen(app: ThingLinksApplication) {
    val client = app.client
    val root = viewModel { RootViewModel(client, app.links, app.versions, app.network) }
    val update by root.reminder.update.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LifecycleEventEffect(Lifecycle.Event.ON_START) { root.reminder.check() }
    LaunchedEffect(client, lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { client.realtime.run() } }
    val toast = rememberToastState()
    val policy = update?.policy
    if (policy != null && update?.advice == UpdateAdvice.REQUIRED) return UpdateScreen(policy)
    CompositionLocalProvider(
        LocalNetworkMonitor provides app.network,
        LocalUnsavedChanges provides root.unsaved,
        LocalCapabilities provides app.capabilities,
    ) {
        Box {
            SessionScreen(client, root.opener)
            OpenerOverlay(root.opener, toast)
        }
    }
    if (policy != null) UpdateDialog(policy, toast, onLater = root.reminder::later, onSkip = root.reminder::skip)
}

@Composable
private fun SessionScreen(client: ThingLinks, opener: TargetOpener) {
    val session by client.session.collectAsStateWithLifecycle()
    val signedIn = session != null
    val tenantId = session?.tenantId
    // 登录态或企业变了就整体重建：导航记录和 ViewModel 都不沿用，不会留下上一家企业的数据
    key(signedIn, tenantId) {
        // 默认会沿用 Activity 的保存状态，页面已经显示时创建会抛异常；这里的 ViewModel 也不需要它
        val owner = rememberViewModelStoreOwner(savedStateRegistryOwner = null)
        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
            when {
                !signedIn -> SignInScreen(viewModel { SignInViewModel(client) })
                tenantId == null -> NoTenantNavigation(client, opener)
                else -> TenantNavigation(client, tenantId, opener)
            }
        }
    }
}
