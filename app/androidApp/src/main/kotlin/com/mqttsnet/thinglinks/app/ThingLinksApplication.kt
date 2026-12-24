package com.mqttsnet.thinglinks.app

import android.app.Application
import android.content.res.Configuration
import com.mqttsnet.thinglinks.PlatformServices
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.log.LogLevel
import com.mqttsnet.thinglinks.core.network.AppEnvironment
import com.mqttsnet.thinglinks.core.network.ClientConfig
import com.mqttsnet.thinglinks.core.startup.StartupPhase
import com.mqttsnet.thinglinks.core.startup.StartupRegistry
import com.mqttsnet.thinglinks.feature.version.VersionChecker
import com.mqttsnet.thinglinks.platform.ConnectivityMonitor
import com.mqttsnet.thinglinks.platform.CrashHandler
import com.mqttsnet.thinglinks.platform.FileCacheStore
import com.mqttsnet.thinglinks.platform.KeystoreSessionStore
import com.mqttsnet.thinglinks.platform.LanguageSettings
import com.mqttsnet.thinglinks.platform.LogcatSink
import com.mqttsnet.thinglinks.platform.PreferencesConsentStore
import com.mqttsnet.thinglinks.platform.PreferencesSkippedVersion
import com.mqttsnet.thinglinks.platform.capability.GeoMapService
import com.mqttsnet.thinglinks.platform.capability.PlatformCapabilities
import java.io.File

/** 界面测试会继承它，换成模拟服务的地址 */
open class ThingLinksApplication : Application() {
    protected open val baseUrl = BuildConfig.BASE_URL
    val environment = AppEnvironment.of(BuildConfig.ENVIRONMENT)

    val startup by lazy { StartupRegistry(PreferencesConsentStore(this), BuildConfig.POLICY_VERSION) }

    val languages by lazy { LanguageSettings(this) }

    /** 共享逻辑的唯一实例，用户同意隐私政策后才创建 */
    val client by lazy {
        ThingLinks(
            ClientConfig(baseUrl, BuildConfig.CLIENT_ID, BuildConfig.CLIENT_SECRET, AppLocalization(languages), environment),
            KeystoreSessionStore(this),
            // 平台的接口上线后，在这里传入 notifications、realtime 和 push，推送通道用 selectPushProvider 选
            PlatformServices(cache = FileCacheStore(File(cacheDir, "data"))),
        )
    }

    val network by lazy { ConnectivityMonitor(this) }
    val capabilities by lazy { PlatformCapabilities(map = GeoMapService(this)) }

    /** 服务端还没有版本接口，source 传 null 时不检查 */
    val versions by lazy { VersionChecker(BuildConfig.VERSION_NAME, source = null, PreferencesSkippedVersion(this)) }
    val links = LinkInbox()

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        languages.refresh()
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
