package com.mqttsnet.thinglinks.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import com.mqttsnet.thinglinks.testing.runComposition
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** 和 RootScreen 相同的写法：企业变了，旧 ViewModel 要清除，切回来也是新的 */
class SessionScopeTest {
    private class Page(val tenant: String?) : ViewModel() {
        var cleared = false

        override fun onCleared() {
            cleared = true
        }
    }

    private class Activity : ViewModelStoreOwner, SavedStateRegistryOwner {
        val registry = LifecycleRegistry.createUnsafe(this)
        private val controller = SavedStateRegistryController.create(this)
        override val lifecycle get() = registry
        override val viewModelStore = ViewModelStore()
        override val savedStateRegistry get() = controller.savedStateRegistry

        init {
            controller.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }
    }

    private suspend fun compose(activity: Activity, store: ViewModelStoreOwner, tenant: State<String?>, seen: MutableList<Page>, block: suspend () -> Unit) = runComposition(
        {
            CompositionLocalProvider(LocalViewModelStoreOwner provides store, LocalLifecycleOwner provides activity, LocalSavedStateRegistryOwner provides activity) {
                val id = tenant.value
                key(id != null, id) {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides rememberViewModelStoreOwner(savedStateRegistryOwner = null)) {
                        val page = viewModel { Page(id) }
                        SideEffect { if (seen.lastOrNull() !== page) seen += page }
                    }
                }
            }
        },
        block,
    )

    @Test
    fun switchingTenantDropsViewModels() = runBlocking {
        val activity = Activity()
        val tenant = mutableStateOf<String?>("1")
        val seen = mutableListOf<Page>()
        compose(activity, activity, tenant, seen) {
            tenant.value = "2"
            delay(60)
            tenant.value = "1"
            delay(60)
            tenant.value = null
            delay(60)
            assertEquals(listOf<String?>("1", "2", "1", null), seen.map { it.tenant })
            assertEquals(4, seen.toSet().size)
            assertEquals(listOf(true, true, true, false), seen.map { it.cleared })
        }
    }

    @Test
    fun rotationKeepsViewModels() = runBlocking {
        val first = Activity()
        val tenant = mutableStateOf<String?>("1")
        val seen = mutableListOf<Page>()
        compose(first, first, tenant, seen) { first.registry.currentState = Lifecycle.State.DESTROYED }
        assertFalse(seen.single().cleared)
        // 新的 Activity 沿用同一个 ViewModelStore
        compose(Activity(), first, tenant, seen) { assertEquals(1, seen.size) }
    }
}
