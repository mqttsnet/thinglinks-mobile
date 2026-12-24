package com.mqttsnet.thinglinks.testing

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 只跑 Compose 的状态和副作用，不画界面。[content] 里不能有控件 */
suspend fun runComposition(content: @Composable () -> Unit, block: suspend () -> Unit) = coroutineScope {
    val clock = BroadcastFrameClock()
    val recomposer = Recomposer(coroutineContext + clock)
    val running = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
    val composition = Composition(NoTree, recomposer)
    composition.setContent(content)
    val frames = launch {
        while (true) {
            Snapshot.sendApplyNotifications()
            clock.sendFrame(System.nanoTime())
            delay(5)
        }
    }
    delay(50)
    block()
    composition.dispose()
    recomposer.cancel()
    running.cancel()
    frames.cancel()
}

private object NoTree : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) = Unit

    override fun insertBottomUp(index: Int, instance: Unit) = Unit

    override fun remove(index: Int, count: Int) = Unit

    override fun move(from: Int, to: Int, count: Int) = Unit

    override fun onClear() = Unit
}
