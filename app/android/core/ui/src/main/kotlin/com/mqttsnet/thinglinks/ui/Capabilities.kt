package com.mqttsnet.thinglinks.ui

import android.content.res.Resources
import androidx.compose.runtime.staticCompositionLocalOf
import com.mqttsnet.thinglinks.platform.capability.CapabilityResult
import com.mqttsnet.thinglinks.platform.capability.PlatformCapabilities
import com.mqttsnet.thinglinks.strings.R

/** 由应用入口提供，预览里全部不可用 */
val LocalCapabilities = staticCompositionLocalOf { PlatformCapabilities() }

/** 要提示给用户的原因，成功和取消时为 null */
fun CapabilityResult<*>.message(resources: Resources): String? = when (this) {
    is CapabilityResult.Success, CapabilityResult.Cancelled -> null
    CapabilityResult.Unsupported -> resources.getString(R.string.capability_unsupported)
    is CapabilityResult.Failed -> message
}
