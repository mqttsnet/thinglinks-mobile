package com.mqttsnet.thinglinks.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.AppInfo
import com.mqttsnet.thinglinks.ui.LocalAppInfo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ThingLinksApplication
        val info = AppInfo(app.environment, BuildConfig.VERSION_NAME)
        setContent { TLTheme { CompositionLocalProvider(LocalAppInfo provides info) { RootScreen(app.startup) { app.client } } } }
    }
}
