package com.mqttsnet.thinglinks.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.startup.StartupRegistry
import com.mqttsnet.thinglinks.feature.auth.SignInScreen
import com.mqttsnet.thinglinks.feature.auth.SignInViewModel

/** @param client 同意隐私政策之后才会取，之前不创建也不发请求 */
@Composable
fun RootScreen(startup: StartupRegistry, client: () -> ThingLinks) {
    val consented by startup.consented.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (consented) SessionScreen(client()) else PrivacyScreen(BuildConfig.TERMS_URL, BuildConfig.PRIVACY_URL, startup::agree)
    }
}

@Composable
private fun SessionScreen(client: ThingLinks) {
    val root = viewModel { RootViewModel(client) }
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
                tenantId == null -> NoTenantNavigation(client, root.invitation)
                else -> TenantNavigation(client, tenantId, root.invitation)
            }
        }
    }
}
