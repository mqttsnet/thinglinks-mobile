package com.mqttsnet.thinglinks.app

import android.app.Application
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.log.LogLevel
import com.mqttsnet.thinglinks.core.network.AppEnvironment
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.startup.StartupPhase
import com.mqttsnet.thinglinks.core.startup.StartupRegistry
import com.mqttsnet.thinglinks.platform.CrashHandler
import com.mqttsnet.thinglinks.platform.KeystoreSessionStore
import com.mqttsnet.thinglinks.platform.LogcatSink
import com.mqttsnet.thinglinks.platform.PreferencesConsentStore

class ThingLinksApplication : Application() {
    val environment = AppEnvironment.of(BuildConfig.ENVIRONMENT)

    val startup by lazy { StartupRegistry(PreferencesConsentStore(this), BuildConfig.POLICY_VERSION) }

    /** 共享逻辑的唯一实例，用户同意隐私政策后才创建 */
    val client by lazy {
        ThingLinks(ClientConfig(BuildConfig.BASE_URL, BuildConfig.CLIENT_ID, BuildConfig.CLIENT_SECRET, environment), KeystoreSessionStore(this))
    }

    override fun onCreate() {
        super.onCreate()
        startup.register("log", StartupPhase.ALWAYS) {
            Log.minimum = if (environment == AppEnvironment.PROD) LogLevel.INFO else LogLevel.DEBUG
            Log.sink = LogcatSink()
        }
        startup.register("crash-handler", StartupPhase.ALWAYS, CrashHandler::install)
        // 崩溃收集、埋点、推送等第三方都登记为 AFTER_CONSENT，不能在别处初始化，例如：
        // startup.register("crash", StartupPhase.AFTER_CONSENT) { CrashReporter.install(自己实现的 CrashSink) }
        startup.start()
    }
}
