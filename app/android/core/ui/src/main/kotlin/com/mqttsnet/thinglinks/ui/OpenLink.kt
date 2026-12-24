package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.strings.R

/** 用系统浏览器打开网页。没有应用能打开时提示，例如没有浏览器的设备 */
@Composable
fun rememberLinkOpener(toast: TLToastState): (url: String) -> Unit {
    val browser = LocalUriHandler.current
    val failed = stringResource(R.string.common_open_failed)
    return { url -> if (runCatching { browser.openUri(url) }.isFailure) toast.show(failed) }
}
