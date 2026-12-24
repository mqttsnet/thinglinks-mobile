package com.mqttsnet.thinglinks.platform.capability

/** 全部系统能力，由应用入口创建，页面从 `LocalCapabilities` 取得。接入真实实现时，只改创建的地方 */
class PlatformCapabilities(
    val wechat: WechatService = UnsupportedService,
    val bluetooth: BluetoothService = UnsupportedService,
    val map: MapService = UnsupportedService,
    val media: MediaService = UnsupportedService,
    val voice: VoiceService = UnsupportedService,
)
