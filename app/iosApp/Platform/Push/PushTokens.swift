#if TL_PUSH
import Foundation
@preconcurrency import Shared

/// 把系统给的推送标识从应用代理转给推送通道。通道启动时设置 `listener`，没有通道时直接丢弃
@MainActor
enum PushTokens {
    static var listener: (any PushListener)?

    static func received(_ token: Data) {
        listener?.onToken(token: token.map { String(format: "%02x", $0) }.joined())
    }

    static func failed(_ error: any Error) {
        listener?.onFailed(reason: error.localizedDescription)
    }
}
#endif
