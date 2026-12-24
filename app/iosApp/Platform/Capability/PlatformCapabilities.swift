/// 全部系统能力，由应用入口创建，页面从 `AppModel` 取得。接入真实实现时，只改创建的地方
@MainActor
struct PlatformCapabilities {
    var wechat: any WechatService = UnsupportedService()
    var bluetooth: any BluetoothService = UnsupportedService()
    var map: any MapService = AppleMapService()
    var media: any MediaService = UnsupportedService()
    var voice: any VoiceService = UnsupportedService()
}
