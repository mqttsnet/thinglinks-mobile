package com.mqttsnet.thinglinks.platform.capability

import android.net.Uri

/** 播放视频和拍摄。权限由实现通过 `PermissionManager` 申请 */
interface MediaService {
    /** 为 false 时页面不显示入口 */
    val available: Boolean

    suspend fun play(url: String): CapabilityResult<Unit>

    /** 返回拍摄结果在本机的位置 */
    suspend fun capture(): CapabilityResult<Uri>
}
