package com.mqttsnet.thinglinks.feature.push

import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.network.ApiException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 把这台手机登记到平台，换标识时更新，退出登录时解绑。推送标识、绑定号和凭证都不写日志 */
public class PushRegistration internal constructor(private val services: PushServices?) {
    private val mutableState = MutableStateFlow(if (services == null) PushState.NOT_BUILT else PushState.IDLE)
    public val state: StateFlow<PushState> = mutableState.asStateFlow()

    /** 只留最新的标识 */
    private val tokens = Channel<String?>(Channel.CONFLATED)
    private var binding: PushBinding? = null
    private var registered: String? = null

    /** 登录并允许通知后运行，一直运行到退出登录。没有编译推送功能时立即返回 */
    @Throws(CancellationException::class)
    public suspend fun run() {
        val services = services ?: return
        retryUnbind()
        // 每次登录都要重新登记，换新的绑定号
        registered = null
        mutableState.value = PushState.REGISTERING
        services.provider.start(object : PushListener {
            override fun onToken(token: String) {
                tokens.trySend(token)
            }

            override fun onFailed(reason: String) {
                Log.warn(TAG, "没有取得推送标识：$reason")
                tokens.trySend(null)
            }
        })
        for (token in tokens) {
            mutableState.value = if (token != null && register(services, token)) PushState.REGISTERED else PushState.FAILED
        }
    }

    /** App 打开着时收到推送，要不要弹提示。发给以前那次登录的不弹 */
    public fun isCurrent(bindingId: String): Boolean = binding?.bindingId == bindingId

    /** 联网后补上断网退出时没做完的解绑。启动和网络恢复时调用 */
    @Throws(CancellationException::class)
    public suspend fun retryUnbind() {
        val services = services ?: return
        val credential = services.store.load(PENDING) ?: return
        try {
            services.backend.unbind(installationId(services), credential)
            services.store.save(PENDING, null)
        } catch (error: ApiException) {
            Log.info(TAG, "解绑还没有完成，联网后再试：${error.kind}")
        }
    }

    /** 退出登录的第一步：先记下凭证，后面哪一步中断了都能补上 */
    internal fun beforeSignOut() = safely("记下解绑凭证") {
        binding?.let { services?.store?.save(PENDING, it.credential) }
    }

    /** @param unbound 平台已经处理了退出，会一起解绑，不用再补 */
    internal fun afterSignOut(unbound: Boolean) {
        val services = services ?: return
        safely("注销本机推送") { services.provider.stop() }
        safely("清空通知栏") { services.provider.clear() }
        if (unbound) safely("清掉解绑凭证") { services.store.save(PENDING, null) }
        binding = null
        registered = null
        mutableState.value = PushState.IDLE
    }

    /** 哪一步失败都不能卡住退出 */
    private fun safely(step: String, block: () -> Unit) {
        try {
            block()
        } catch (error: Exception) {
            Log.warn(TAG, "${step}失败", error)
        }
    }

    private suspend fun register(services: PushServices, token: String): Boolean {
        if (token == registered) return true
        return try {
            binding = services.backend.bind(installationId(services), services.provider.channel, token)
            registered = token
            true
        } catch (error: ApiException) {
            Log.warn(TAG, "登记推送失败：${error.kind}")
            false
        }
    }

    /** 代表这次安装，随机生成，和设备无关 */
    @OptIn(ExperimentalUuidApi::class)
    private fun installationId(services: PushServices): String =
        services.store.load(INSTALLATION) ?: Uuid.random().toString().also { services.store.save(INSTALLATION, it) }

    private companion object {
        const val TAG = "push"
        const val PENDING = "pending-unbind"
        const val INSTALLATION = "installation"
    }
}
