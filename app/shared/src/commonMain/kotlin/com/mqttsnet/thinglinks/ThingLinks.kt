package com.mqttsnet.thinglinks

import com.mqttsnet.thinglinks.core.network.ApiClient
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.core.session.SessionStore
import com.mqttsnet.thinglinks.feature.space.SpaceRepository
import kotlinx.coroutines.flow.StateFlow

/** 共享逻辑的唯一入口，App 启动时创建一个。 */
public class ThingLinks(config: ClientConfig, store: SessionStore) {
    private val api = ApiClient(config, store)

    /** 当前登录态，null 表示未登录 */
    public val session: StateFlow<Session?> = api.session

    public val spaces: SpaceRepository = SpaceRepository(api)

    /** 只清除本机登录态 */
    public fun signOut() {
        api.update(null)
    }
}
