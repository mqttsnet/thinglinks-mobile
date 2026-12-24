import Foundation

/// 微信登录和分享。接入前要在微信开放平台取得 AppID
@MainActor
protocol WechatService {
    /// 为 false 时页面不显示入口
    var available: Bool { get }

    /// 返回授权码，由服务端用它确认身份
    func authorize() async -> CapabilityResult<String>
    func share(_ content: ShareContent) async -> CapabilityResult<Void>
}

struct ShareContent {
    let title: String
    var summary: String?
    let url: URL
}
