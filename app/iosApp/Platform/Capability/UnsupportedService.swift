import Foundation

/// 还没有接入的能力都用它，页面看到 `available` 是 false 就不显示入口
struct UnsupportedService: WechatService, BluetoothService, MediaService, VoiceService {
    let available = false

    func authorize() async -> CapabilityResult<String> { .unsupported }
    func share(_: ShareContent) async -> CapabilityResult<Void> { .unsupported }

    func scan(_: [String]) async -> CapabilityResult<AsyncStream<BluetoothDevice>> { .unsupported }
    func stopScan() {}
    func connect(_: String) async -> CapabilityResult<any BluetoothConnection> { .unsupported }

    func play(_: URL) async -> CapabilityResult<Void> { .unsupported }
    func capture() async -> CapabilityResult<URL> { .unsupported }

    func record() async -> CapabilityResult<any VoiceRecording> { .unsupported }
    func recognize() async -> CapabilityResult<AsyncStream<String>> { .unsupported }
}
