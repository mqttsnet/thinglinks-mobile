import Foundation

/// 播放视频和拍摄。权限由实现通过 `PermissionManager` 申请
@MainActor
protocol MediaService {
    /// 为 false 时页面不显示入口
    var available: Bool { get }

    func play(_ url: URL) async -> CapabilityResult<Void>
    /// 返回拍摄结果在本机的位置
    func capture() async -> CapabilityResult<URL>
}
