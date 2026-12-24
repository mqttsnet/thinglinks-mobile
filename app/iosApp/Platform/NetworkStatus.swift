import Network
import Observation

/// 手机有没有连上网络，断网后恢复时通知页面刷新。
/// 没有实现共享逻辑里的 `NetworkMonitor`：它要返回 StateFlow，Swift 里创建不了。规则和它的 `recovered()` 相同
@MainActor
@Observable
final class NetworkStatus {
    /// 每恢复一次加一，一开始就有网络时不算
    private(set) var recoveries = 0

    func run() async {
        var online = true
        for await path in NWPathMonitor() {
            let connected = path.status == .satisfied
            if connected, !online { recoveries += 1 }
            online = connected
        }
    }
}
