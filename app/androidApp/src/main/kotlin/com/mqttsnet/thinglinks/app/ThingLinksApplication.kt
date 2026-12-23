package com.mqttsnet.thinglinks.app

import android.app.Application
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.platform.KeystoreSessionStore

class ThingLinksApplication : Application() {
    /** 共享逻辑的唯一实例 */
    val client by lazy {
        ThingLinks(ClientConfig(BuildConfig.BASE_URL, BuildConfig.CLIENT_ID, BuildConfig.CLIENT_SECRET), KeystoreSessionStore(this))
    }
}
