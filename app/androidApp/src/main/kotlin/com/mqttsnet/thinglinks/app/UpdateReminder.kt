package com.mqttsnet.thinglinks.app

import android.os.SystemClock
import com.mqttsnet.thinglinks.feature.version.Update
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours

/** @param now 开机后经过的毫秒数，包括休眠。用户改系统时间不影响它 */
class UpdateReminder(private val checker: VersionChecker, private val scope: CoroutineScope, private val now: () -> Long = SystemClock::elapsedRealtime) {
    private val mutableUpdate = MutableStateFlow<Update?>(null)

    /** 要提醒用户的更新，没有时为 null */
    val update = mutableUpdate.asStateFlow()
    private var checkedAt: Long? = null

    /** 每次进入前台都调用，距离上次不到 6 小时时不检查 */
    fun check() {
        val time = now()
        checkedAt?.let { if (time - it < INTERVAL) return }
        checkedAt = time
        scope.launch { checker.check()?.let { mutableUpdate.value = it } }
    }

    fun later() {
        mutableUpdate.value = null
    }

    fun skip() {
        mutableUpdate.value?.let(checker::skip)
        later()
    }

    private companion object {
        val INTERVAL = 6.hours.inWholeMilliseconds
    }
}
