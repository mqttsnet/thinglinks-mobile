package com.mqttsnet.thinglinks.platform.capability

import android.net.Uri
import kotlinx.coroutines.flow.Flow

/** 录音和语音识别。权限由实现通过 `PermissionManager` 申请 */
interface VoiceService {
    /** 为 false 时页面不显示入口 */
    val available: Boolean

    /** 开始录音，说完后调用返回的 [VoiceRecording.stop] */
    suspend fun record(): CapabilityResult<VoiceRecording>

    /** 边说边返回文字，每次都是到目前为止的全部 */
    suspend fun recognize(): CapabilityResult<Flow<String>>
}

interface VoiceRecording {
    /** 结束录音，返回录音在本机的位置 */
    suspend fun stop(): CapabilityResult<Uri>
}
