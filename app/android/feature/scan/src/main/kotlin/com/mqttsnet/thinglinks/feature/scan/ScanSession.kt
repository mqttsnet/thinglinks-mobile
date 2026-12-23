package com.mqttsnet.thinglinks.feature.scan

import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode

/**
 * 决定识别到的内容怎么处理。镜头对着同一张码时每一帧都会识别到，所以邀请只处理一次，
 * 同一个不认识的码隔一会儿才再提示。
 *
 * @param now 单位毫秒
 */
class ScanSession(private val onInvitation: (SpaceInvitationCode) -> Unit, private val onInvalid: () -> Unit, private val now: () -> Long = System::currentTimeMillis) {
    private var finished = false
    private var invalid: String? = null
    private var invalidAt = 0L

    fun found(text: String) {
        if (finished) return
        val code = SpaceInvitationCode.parse(text)
        if (code != null) {
            finished = true
            onInvitation(code)
            return
        }
        val time = now()
        if (text == invalid && time - invalidAt < REPEAT_MILLIS) return
        invalid = text
        invalidAt = time
        onInvalid()
    }

    private companion object {
        /** 和短提示的显示时间差不多，提示消失后还对着这张码再说一次 */
        const val REPEAT_MILLIS = 4_000
    }
}
