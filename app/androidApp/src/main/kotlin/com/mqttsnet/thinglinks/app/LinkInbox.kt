package com.mqttsnet.thinglinks.app

import com.mqttsnet.thinglinks.feature.open.OpenTarget
import com.mqttsnet.thinglinks.feature.open.PendingTarget
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * 从应用外面点进来的链接，例如通知。用户同意隐私政策之前还没有 [PendingTarget]，先留在这里。
 *
 * 任何应用都能发来链接，所以只保留 [OpenTarget.parse] 认识的，也不写日志。跟随进程，只在主线程使用。
 */
class LinkInbox {
    private class Link(val text: String, val target: OpenTarget)

    /** 这个进程里最近收到的，处理完也留着，用来判断进程有没有重启过 */
    private var last: Link? = null
    private val waiting = MutableStateFlow<OpenTarget?>(null)
    private var pending: PendingTarget? = null

    fun receive(text: String) {
        val link = Link(text, OpenTarget.parse(text) ?: return)
        last = link
        waiting.value = link.target
    }

    /** 还没有处理完的链接。系统回收进程时，由界面保存下来 */
    val unfinished: String?
        get() = last?.takeIf { waiting.value != null || pending?.current?.value?.target == it.target }?.text

    /** 界面重建时调用。进程没有重启过的，内存里还在，不能再处理一次 */
    fun restore(text: String) {
        if (last == null) receive(text)
    }

    /** 同意隐私政策后一直运行，把链接交出去 */
    suspend fun deliver(pending: PendingTarget) {
        this.pending = pending
        waiting.collect { target ->
            if (target == null) return@collect
            waiting.value = null
            pending.offer(target)
        }
    }
}
