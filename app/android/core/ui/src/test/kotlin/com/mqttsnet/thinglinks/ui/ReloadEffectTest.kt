package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mqttsnet.thinglinks.core.network.NetworkMonitor
import com.mqttsnet.thinglinks.testing.runComposition
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** 进入页面、回到前台、断网恢复时加载，看不到的页面不加载 */
@OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
class ReloadEffectTest {
    private class Page : LifecycleOwner {
        val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle get() = registry
    }

    private class Network(start: Boolean) : NetworkMonitor {
        override val online = MutableStateFlow(start)
    }

    private val main = newSingleThreadContext("main")

    private fun compose(page: Page, network: Network, content: @Composable () -> Unit, block: suspend () -> Unit) = runBlocking {
        Dispatchers.setMain(main)
        withContext(main) {
            runComposition({ CompositionLocalProvider(LocalLifecycleOwner provides page, LocalNetworkMonitor provides network, content = content) }, block)
        }
        Dispatchers.resetMain()
        main.close()
    }

    @Test
    fun reload() {
        val page = Page()
        val network = Network(true)
        val key = mutableStateOf(1)
        var loads = 0
        page.registry.currentState = Lifecycle.State.CREATED
        compose(page, network, { ReloadEffect(key.value) { loads++ } }) {
            suspend fun expect(count: Int, why: String) {
                delay(50)
                assertEquals(count, loads, why)
            }
            expect(0, "还没显示")
            page.registry.currentState = Lifecycle.State.RESUMED
            expect(1, "进入页面")
            network.online.value = false
            expect(1, "断网时不加载")
            network.online.value = true
            expect(2, "恢复后加载")
            key.value = 2
            expect(3, "权限变了")
            network.online.value = false
            page.registry.currentState = Lifecycle.State.CREATED
            network.online.value = true
            expect(3, "看不到的页面不加载")
            page.registry.currentState = Lifecycle.State.STARTED
            expect(4, "回到页面")
        }
    }

    @Test
    fun recover() {
        val page = Page()
        val network = Network(false)
        var loads = 0
        page.registry.currentState = Lifecycle.State.RESUMED
        compose(page, network, { RecoverEffect { loads++ } }) {
            assertEquals(0, loads, "没有网络时不加载")
            network.online.value = true
            delay(50)
            assertEquals(1, loads)
        }
    }

    @Test
    fun unsaved() {
        val page = Page()
        val changes = UnsavedChanges()
        val changed = mutableStateOf(false)
        val shown = mutableStateOf(true)
        compose(page, Network(true), { CompositionLocalProvider(LocalUnsavedChanges provides changes) { if (shown.value) TrackUnsaved(changed.value) } }) {
            assertFalse(changes.any)
            changed.value = true
            delay(50)
            assertTrue(changes.any)
            changed.value = false
            delay(50)
            assertFalse(changes.any)
            changed.value = true
            delay(50)
            shown.value = false
            delay(50)
            assertFalse(changes.any, "离开页面后不再算")
        }
    }
}
