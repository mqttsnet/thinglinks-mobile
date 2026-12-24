package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.data.CacheStore
import com.mqttsnet.thinglinks.core.data.LocalCache
import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.network.FileTransfer
import com.mqttsnet.thinglinks.core.realtime.RealtimeChannel
import com.mqttsnet.thinglinks.core.realtime.RealtimeTransport
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.access.AccessRepository
import com.mqttsnet.thinglinks.feature.auth.AuthRepository
import com.mqttsnet.thinglinks.feature.dict.DictRepository
import com.mqttsnet.thinglinks.feature.open.NotificationCheck
import com.mqttsnet.thinglinks.feature.open.NotificationConfirmer
import com.mqttsnet.thinglinks.feature.open.NotificationTarget
import com.mqttsnet.thinglinks.feature.open.OpenStep
import com.mqttsnet.thinglinks.feature.open.PendingTarget
import com.mqttsnet.thinglinks.feature.parameter.ParameterRepository
import com.mqttsnet.thinglinks.feature.push.PushRegistration
import com.mqttsnet.thinglinks.feature.push.PushServices
import com.mqttsnet.thinglinks.feature.space.SpaceRepository
import com.mqttsnet.thinglinks.feature.tenant.TenantRepository
import com.mqttsnet.thinglinks.feature.user.UserRepository
import kotlinx.coroutines.flow.StateFlow
import kotlin.coroutines.cancellation.CancellationException

/**
 * 由两端提供的能力，没有提供的功能自动停用。
 *
 * @property cache 本地缓存写到哪里
 * @property realtime 实时通道怎么连接
 * @property notifications 怎么确认通知是不是本人的
 * @property push 推送通道和登记接口
 */
public class PlatformServices(
    internal val cache: CacheStore? = null,
    internal val realtime: RealtimeTransport? = null,
    internal val notifications: NotificationConfirmer? = null,
    internal val push: PushServices? = null,
)

/** 共享逻辑的唯一入口，App 启动时创建一个。 */
public class ThingLinks internal constructor(api: ApiClient, private val services: PlatformServices = PlatformServices()) {
    public constructor(config: ClientConfig, store: SessionStore) : this(ApiClient(config, store))
    public constructor(config: ClientConfig, store: SessionStore, services: PlatformServices) : this(ApiClient(config, store), services)

    /** 当前登录态，null 表示未登录 */
    public val session: StateFlow<Session?> = api.session

    /** 上一次退出是因为登录失效，而不是用户自己退出。登录页用它说明原因 */
    public val sessionExpired: Boolean by api::sessionExpired

    /** 推送登记 */
    public val push: PushRegistration = PushRegistration(services.push)

    public val access: AccessRepository = AccessRepository(api)
    public val auth: AuthRepository = AuthRepository(api, push)
    public val tenants: TenantRepository = TenantRepository(api)
    public val users: UserRepository = UserRepository(api)
    public val spaces: SpaceRepository = SpaceRepository(api)

    /** 扫码、链接、通知要打开的目标 */
    public val pending: PendingTarget = PendingTarget(api.session.value)

    /** 上传和下载 */
    public val files: FileTransfer = FileTransfer(api)
    internal val cache: LocalCache = LocalCache(services.cache, api.session.value)

    /** 平台的数据字典 */
    public val dicts: DictRepository = DictRepository(api, cache)

    /** 平台的系统参数 */
    public val parameters: ParameterRepository = ParameterRepository(api)

    /** 实时数据。没有配置时页面用定时查询 */
    public val realtime: RealtimeChannel = RealtimeChannel(api.session, services.realtime)

    init {
        api.onSessionChange { _, after, expired ->
            cache.onSession(after)
            pending.onSession(after, expired)
        }
        access.onChange = pending::onAccess
    }

    /** [pending] 走到 [OpenStep.CONFIRM] 时调用 */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun checkNotification(target: NotificationTarget): NotificationCheck = when (services.notifications?.isMine(target)) {
        true -> NotificationCheck.MINE
        false -> NotificationCheck.NOT_MINE
        null -> NotificationCheck.UNSUPPORTED
    }
}
