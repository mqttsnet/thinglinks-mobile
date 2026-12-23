import AVFoundation
@preconcurrency import Shared
import UIKit

/// 一项权限的系统接口
private struct PermissionHandler {
    let status: @MainActor () async -> PermissionStatus
    let request: @MainActor () async -> PermissionStatus
}

/// 查询和申请系统权限的唯一入口，页面一般用 `PermissionGate`
@MainActor
enum PermissionManager {
    /// 接入新的权限时，在 Info.plist 补上用途说明，再在这里登记。
    /// 没有用到的不能先写好：安装包里引用了接口却没有用途说明，上传商店会被退回
    private static let handlers: [SystemPermission: PermissionHandler] = [
        .camera: PermissionHandler(status: { cameraStatus }, request: {
            _ = await AVCaptureDevice.requestAccess(for: .video)
            return cameraStatus
        }),
    ]

    static func status(_ permission: SystemPermission) async -> PermissionStatus {
        await handler(permission)?.status() ?? .unsupported
    }

    /// 已经有结果时直接返回，不会再弹出系统提示
    static func request(_ permission: SystemPermission) async -> PermissionStatus {
        guard let handler = handler(permission) else { return .unsupported }
        let status = await handler.status()
        return status == .denied ? await handler.request() : status
    }

    static func openSettings() {
        guard let url = URL(string: UIApplication.openSettingsURLString) else { return }
        UIApplication.shared.open(url)
    }

    /// 没有用途说明就申请，系统会直接结束应用，所以先检查
    private static func handler(_ permission: SystemPermission) -> PermissionHandler? {
        if let key = permission.usageKey, Bundle.main.object(forInfoDictionaryKey: key) == nil {
            Log.shared.warn(tag: "permission", message: "没有声明 \(key)，不能使用 \(permission)", error: nil)
            return nil
        }
        guard let handler = handlers[permission] else {
            Log.shared.warn(tag: "permission", message: "还没有接入 \(permission)", error: nil)
            return nil
        }
        return handler
    }

    private static var cameraStatus: PermissionStatus {
        // 模拟器没有相机
        guard AVCaptureDevice.default(for: .video) != nil else { return .unsupported }
        return switch AVCaptureDevice.authorizationStatus(for: .video) {
        case .authorized: .granted
        case .notDetermined: .denied
        case .denied, .restricted: .blocked
        @unknown default: .blocked
        }
    }
}
