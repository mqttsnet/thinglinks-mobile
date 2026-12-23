package com.mqttsnet.thinglinks.feature.open

import com.mqttsnet.thinglinks.core.network.ApiException
import kotlin.coroutines.cancellation.CancellationException

/** 用通知编号向平台确认是不是当前登录的人的。服务端还没有接口，先留着 */
public interface NotificationConfirmer {
    /** 不是本人的返回 false。请求失败抛出 [ApiException] */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun isMine(target: NotificationTarget): Boolean
}

public enum class NotificationCheck {
    MINE,

    /** 提示“这条通知属于另一个账号”，不切换企业 */
    NOT_MINE,

    /** 还没有接入，不能当成本人的 */
    UNSUPPORTED,
}
