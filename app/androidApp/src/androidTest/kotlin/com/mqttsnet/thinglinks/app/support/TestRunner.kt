package com.mqttsnet.thinglinks.app.support

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import com.mqttsnet.thinglinks.app.ThingLinksApplication

/** 用连着模拟服务的应用跑测试，不会连到真实服务 */
class TestRunner : AndroidJUnitRunner() {
    override fun newApplication(loader: ClassLoader, name: String, context: Context): Application = super.newApplication(loader, TestApplication::class.java.name, context)
}

class TestApplication : ThingLinksApplication() {
    val platform = MockPlatform()
    override val baseUrl get() = platform.url
}
