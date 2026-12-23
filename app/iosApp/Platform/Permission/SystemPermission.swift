/// 需要用户允许才能使用的系统能力
enum SystemPermission {
    case camera, photos, location, microphone, bluetooth, notifications

    /// 用到时才在 `Config/Info.plist` 补上的用途说明，提前声明会被商店拒审
    var usageKey: String? {
        switch self {
        case .camera: "NSCameraUsageDescription"
        case .photos: "NSPhotoLibraryUsageDescription"
        case .location: "NSLocationWhenInUseUsageDescription"
        case .microphone: "NSMicrophoneUsageDescription"
        case .bluetooth: "NSBluetoothAlwaysUsageDescription"
        // 通知不需要用途说明
        case .notifications: nil
        }
    }
}

enum PermissionStatus {
    case granted
    /// 只允许了一部分，例如部分照片、模糊定位
    case limited
    /// 还可以再问
    case denied
    /// 只能去系统设置里打开
    case blocked
    /// 设备没有这项能力，或者还没有接入
    case unsupported
}
