package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.access.AccessRepository
import com.mqttsnet.thinglinks.feature.auth.AuthRepository
import com.mqttsnet.thinglinks.feature.space.SpaceRepository
import com.mqttsnet.thinglinks.feature.tenant.TenantRepository
import com.mqttsnet.thinglinks.feature.user.UserRepository
import kotlinx.coroutines.flow.StateFlow

/** 共享逻辑的唯一入口，App 启动时创建一个。 */
public class ThingLinks internal constructor(api: ApiClient) {
    public constructor(config: ClientConfig, store: SessionStore) : this(ApiClient(config, store))

    /** 当前登录态，null 表示未登录 */
    public val session: StateFlow<Session?> = api.session

    /** 上一次退出是因为登录失效，而不是用户自己退出。登录页用它说明原因 */
    public val sessionExpired: Boolean by api::sessionExpired

    public val access: AccessRepository = AccessRepository(api)
    public val auth: AuthRepository = AuthRepository(api)
    public val tenants: TenantRepository = TenantRepository(api)
    public val users: UserRepository = UserRepository(api)
    public val spaces: SpaceRepository = SpaceRepository(api)
}
