import Foundation

/// 使用系统能力的结果。页面只处理这四种，不判断平台
enum CapabilityResult<Value> {
    case success(Value)
    /// 用户自己取消的，不用提示
    case cancelled
    /// 设备没有这项能力，或者还没有接入
    case unsupported
    case failed(String)

    /// 要提示给用户的原因，成功和取消时为 nil
    var message: String? {
        switch self {
        case .success, .cancelled: nil
        case .unsupported: String(localized: "capability.unsupported")
        case let .failed(message): message
        }
    }
}
