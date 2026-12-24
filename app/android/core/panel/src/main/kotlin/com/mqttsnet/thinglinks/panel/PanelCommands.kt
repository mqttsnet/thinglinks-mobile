package com.mqttsnet.thinglinks.panel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import com.mqttsnet.thinglinks.core.log.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration

/** 下发命令以后的进展 */
enum class CommandState {
    Waiting,
    Success,
    Failed,

    /** 设备没有回应，不代表没有执行 */
    Timeout,
}

/**
 * 一个面板里正在执行的命令。由页面的 ViewModel 创建，旋转屏幕时命令不中断，状态也还在。
 *
 * @param timeout 等多久没有回应算超时，之后才到的结果不再理会，以设备上报的为准
 * @param send 下发命令，设备执行完再返回，失败时抛出异常。命令和参数的写法见 [PanelContext.send]
 */
@Stable
class PanelCommands(
    private val scope: CoroutineScope,
    private val timeout: Duration,
    private val send: suspend (command: String, params: Map<String, String>) -> Unit,
) {
    private val states = mutableStateMapOf<String, CommandState>()
    private var latest = emptyMap<String, String>()

    fun state(command: String): CommandState? = states[command]

    /** 同一条命令没有结果之前不能重复下发 */
    internal fun run(command: String, params: Map<String, String>) {
        if (states[command] == CommandState.Waiting) return
        states[command] = CommandState.Waiting
        scope.launch {
            states[command] = try {
                withTimeout(timeout) { send(command, params) }
                CommandState.Success
            } catch (_: TimeoutCancellationException) {
                CommandState.Timeout
            } catch (error: Exception) {
                // 页面关了才往外抛，其他情况都要有结果，否则会一直显示“正在执行”
                if (error is CancellationException) ensureActive()
                Log.warn("panel", "执行失败：$command", error)
                CommandState.Failed
            }
        }
    }

    /** 设备上报了新的值，之前的结果不用再提示 */
    internal fun reported(values: Map<String, String>) {
        val before = latest
        latest = values
        values.forEach { (path, value) -> if (before[path] != value && states[path] != CommandState.Waiting) states -= path }
    }
}
