package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf

/** 正在显示的页面里有没有还没保存的内容 */
class UnsavedChanges {
    private val pages = mutableSetOf<Any>()
    val any: Boolean get() = pages.isNotEmpty()

    internal fun add(page: Any) {
        pages += page
    }

    internal fun remove(page: Any) {
        pages -= page
    }
}

/** 由根页面提供 */
val LocalUnsavedChanges = staticCompositionLocalOf { UnsavedChanges() }

/** 表单页用它登记。换企业会关掉所有页面，有没保存的内容时先问用户 */
@Composable
fun TrackUnsaved(changed: Boolean) {
    val changes = LocalUnsavedChanges.current
    DisposableEffect(changes, changed) {
        val page = Any()
        if (changed) changes.add(page)
        onDispose { changes.remove(page) }
    }
}
