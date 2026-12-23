package com.mqttsnet.thinglinks.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val client = (application as ThingLinksApplication).client
        setContent { TLTheme { RootScreen(client) } }
    }
}
