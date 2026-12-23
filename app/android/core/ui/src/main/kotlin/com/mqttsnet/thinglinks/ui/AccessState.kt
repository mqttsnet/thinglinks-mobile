package com.mqttsnet.thinglinks.ui

import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.AccessState

/** 还没取到权限时按没有权限处理，入口先不显示 */
val AccessState.access: Access get() = (this as? AccessState.Ready)?.access ?: Access(emptySet())
