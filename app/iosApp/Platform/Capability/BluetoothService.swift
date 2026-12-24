import Foundation

/// 低功耗蓝牙，用来给设备配网。权限由实现通过 `PermissionManager` 申请
@MainActor
protocol BluetoothService {
    /// 为 false 时页面不显示入口
    var available: Bool { get }

    /// 只找提供这些服务的设备，一直返回到调用 `stopScan`
    func scan(_ serviceIds: [String]) async -> CapabilityResult<AsyncStream<BluetoothDevice>>
    func stopScan()
    func connect(_ id: String) async -> CapabilityResult<any BluetoothConnection>
}

struct BluetoothDevice: Identifiable, Sendable {
    /// 系统分配的编号，换一台手机会变
    let id: String
    let name: String?
    /// 信号强度，越接近 0 越强
    let rssi: Int
}

@MainActor
protocol BluetoothConnection {
    func read(service: String, characteristic: String) async -> CapabilityResult<Data>
    func write(_ data: Data, service: String, characteristic: String) async -> CapabilityResult<Void>
    func close()
}
