package com.mqttsnet.thinglinks.feature.push

import com.mqttsnet.thinglinks.core.network.ApiException
import kotlin.coroutines.cancellation.CancellationException

/** 一个推送通道，由两端实现。一台手机只启用一个 */
public interface PushProvider {
    /** 例如 `apns`、`huawei` */
    public val channel: String

    /** 向系统申请推送标识。标识以后变化时也要回调，失败时 [PushListener.onFailed] */
    public fun start(listener: PushListener)

    /** 注销本机推送，删除标识 */
    public fun stop()

    /** 撤掉通知栏里的一条 */
    public fun remove(notificationId: String)
    public fun clear()
}

public interface PushListener {
    public fun onToken(token: String)
    public fun onFailed(reason: String)
}

/** @property credential 只能用来解绑。断网退出后登录令牌已经没有了，联网后靠它解绑 */
public data class PushBinding(val bindingId: String, val credential: String) {
    /** 避免随日志输出 */
    override fun toString(): String = "PushBinding"
}

/** 平台的推送登记接口。还没有上线，先留着 */
public interface PushBackend {
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun bind(installationId: String, channel: String, token: String): PushBinding

    /** 不要求登录 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun unbind(installationId: String, credential: String)
}

/** 保存安装编号和待解绑的凭证，由两端实现。不能随卸载保留，iOS 不要存进钥匙串 */
public interface PushStore {
    public fun load(name: String): String?

    /** 传入 null 表示删除 */
    public fun save(name: String, value: String?)
}

/** 三样都有才启用推送 */
public class PushServices(internal val provider: PushProvider, internal val backend: PushBackend, internal val store: PushStore)

public enum class PushState {
    /** 没有编译推送功能 */
    NOT_BUILT,

    /** 还没有申请标识，等用户登录并允许通知 */
    IDLE,
    REGISTERING,
    REGISTERED,
    FAILED,
}
