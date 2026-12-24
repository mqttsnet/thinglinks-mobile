package com.mqttsnet.thinglinks.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.AppInfo
import com.mqttsnet.thinglinks.ui.LocalAppInfo
import com.mqttsnet.thinglinks.ui.LocalLanguages

class MainActivity : ComponentActivity() {
    private val app get() = application as ThingLinksApplication

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // 这时还取不到 application
        val languages = (base.applicationContext as ThingLinksApplication).languages
        languages.refresh()
        applyOverrideConfiguration(languages.configuration())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        when {
            // 重建时系统会再给一次原来的 intent，只能看自己保存的
            savedInstanceState != null -> savedInstanceState.getString(LINK)?.let(app.links::restore)
            // 从最近任务里打开的，链接以前处理过了
            intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 -> receive(intent)
        }
        // 导航组件会按 intent 直接打开内部页面。其他应用也能传 intent 进来，所以换成空的
        intent = Intent()
        val info = AppInfo(app.environment, BuildConfig.VERSION_NAME)
        setContent { TLTheme { CompositionLocalProvider(LocalAppInfo provides info, LocalLanguages provides app.languages) { RootScreen(app) } } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(LINK, app.links.unfinished)
    }

    /** 只取链接的文字，附加参数一律不看 */
    private fun receive(intent: Intent) {
        val link = intent.data?.takeIf { intent.action == Intent.ACTION_VIEW && it.scheme == "thinglinks" } ?: return
        app.links.receive(link.toString())
    }

    private companion object {
        const val LINK = "link"
    }
}
