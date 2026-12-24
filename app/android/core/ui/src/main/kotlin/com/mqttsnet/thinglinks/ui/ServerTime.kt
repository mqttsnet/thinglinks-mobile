package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

/** 按界面语言显示服务端的时间（`yyyy-MM-dd HH:mm:ss`），不带秒 */
@Composable
@ReadOnlyComposable
fun serverTime(text: String): String = currentLanguage.dateTime(text)
