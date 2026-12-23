package com.mqttsnet.thinglinks.core.startup

import com.mqttsnet.thinglinks.core.log.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 保存用户同意过的协议版本。只存在本机，和登录态无关，退出登录不清除 */
public interface PrivacyConsentStore {
    public fun load(): String?
    public fun save(version: String)
}

public enum class StartupPhase {
    /** 不涉及个人信息，启动就执行，例如本机日志 */
    ALWAYS,

    /** 第三方组件，或者会读取设备信息的能力，用户同意隐私政策后才执行 */
    AFTER_CONSENT,
}

/**
 * 所有启动时要做的事都在这里登记，保证同意隐私政策之前不会初始化第三方。
 * 只在主线程使用。规则由 contracts/cases/startup.json 约束。
 *
 * @param policyVersion 当前的协议版本，和用户同意过的不同时要重新同意
 */
public class StartupRegistry(private val store: PrivacyConsentStore, private val policyVersion: String) {
    private class Task(val name: String, val phase: StartupPhase, val run: () -> Unit)

    private val names = mutableSetOf<String>()
    private val waiting = mutableListOf<Task>()
    private var started = false
    private val mutableConsented = MutableStateFlow(store.load() == policyVersion)

    /** 用户有没有同意当前版本的协议 */
    public val consented: StateFlow<Boolean> = mutableConsented.asStateFlow()

    /** 已经启动后再登记的，条件满足就立即执行。同一个名称只能登记一次 */
    public fun register(name: String, phase: StartupPhase, run: () -> Unit) {
        if (!names.add(name)) {
            Log.warn(TAG, "重复登记：$name")
            return
        }
        waiting += Task(name, phase, run)
        runReady()
    }

    public fun start() {
        started = true
        runReady()
    }

    /** 同意后立即执行等待中的，不用重启 */
    public fun agree() {
        store.save(policyVersion)
        mutableConsented.value = true
        runReady()
    }

    private fun runReady() {
        if (!started) return
        while (true) {
            // 不需要同意的先执行，其他能力出错时才有日志可记
            val task = waiting.find { it.phase == StartupPhase.ALWAYS } ?: waiting.firstOrNull { consented.value } ?: return
            // 先移除再执行，执行中又登记了别的也不会重复
            waiting -= task
            try {
                task.run()
            } catch (error: Throwable) {
                // 一项失败不能影响启动和其他项。第三方缺少本地库时抛出的是 Error
                Log.error(TAG, "初始化失败：${task.name}", error)
            }
        }
    }

    private companion object {
        const val TAG = "startup"
    }
}
