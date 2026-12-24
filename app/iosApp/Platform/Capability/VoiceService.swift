import Foundation

/// 录音和语音识别。权限由实现通过 `PermissionManager` 申请
@MainActor
protocol VoiceService {
    /// 为 false 时页面不显示入口
    var available: Bool { get }

    /// 开始录音，说完后调用返回的 `stop`
    func record() async -> CapabilityResult<any VoiceRecording>
    /// 边说边返回文字，每次都是到目前为止的全部
    func recognize() async -> CapabilityResult<AsyncStream<String>>
}

@MainActor
protocol VoiceRecording {
    /// 结束录音，返回录音在本机的位置
    func stop() async -> CapabilityResult<URL>
}
