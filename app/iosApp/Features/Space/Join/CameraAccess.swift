import AVFoundation

/// 能不能用相机扫码
enum CameraAccess {
    /// 正在询问用户
    case asking
    case granted
    case denied
    /// 模拟器，或者没有相机
    case unsupported

    /// 第一次使用时由系统询问
    static func request() async -> CameraAccess {
        guard AVCaptureDevice.default(for: .video) != nil else { return .unsupported }
        return await AVCaptureDevice.requestAccess(for: .video) ? .granted : .denied
    }
}
