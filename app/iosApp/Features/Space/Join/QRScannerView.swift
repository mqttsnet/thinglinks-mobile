@preconcurrency import AVFoundation
import SwiftUI
import UIKit

/// 相机画面，识别二维码。用 AVFoundation，部分支持 iOS 17 的设备用不了 VisionKit 的扫描控件
struct QRScannerView: UIViewRepresentable {
    /// 变为 false 后停止识别，再变为 true 时继续
    let running: Bool
    let onScan: (String) -> Void

    func makeCoordinator() -> QRScanner { QRScanner() }

    func makeUIView(context: Context) -> PreviewView {
        let view = PreviewView()
        view.preview.session = context.coordinator.session
        view.preview.videoGravity = .resizeAspectFill
        return view
    }

    func updateUIView(_: PreviewView, context: Context) {
        context.coordinator.onScan = onScan
        context.coordinator.setRunning(running)
    }

    static func dismantleUIView(_: PreviewView, coordinator: QRScanner) {
        coordinator.setRunning(false)
    }

    final class PreviewView: UIView {
        override class var layerClass: AnyClass { AVCaptureVideoPreviewLayer.self }
        var preview: AVCaptureVideoPreviewLayer { layer as! AVCaptureVideoPreviewLayer }
    }
}

@MainActor
final class QRScanner: NSObject, AVCaptureMetadataOutputObjectsDelegate {
    let session = AVCaptureSession()
    var onScan: (String) -> Void = { _ in }
    /// 启动和停止会阻塞，不能放在主线程
    private let queue = DispatchQueue(label: "com.mqttsnet.thinglinks.scanner")
    private var running = false
    private var configured = false

    func setRunning(_ running: Bool) {
        guard running != self.running else { return }
        self.running = running
        if running, !configured {
            configured = true
            configure()
        }
        queue.async { [session] in
            if running { session.startRunning() } else { session.stopRunning() }
        }
    }

    private func configure() {
        let output = AVCaptureMetadataOutput()
        guard let camera = AVCaptureDevice.default(for: .video),
              let input = try? AVCaptureDeviceInput(device: camera),
              session.canAddInput(input), session.canAddOutput(output)
        else { return }
        session.beginConfiguration()
        session.addInput(input)
        session.addOutput(output)
        output.setMetadataObjectsDelegate(self, queue: .main)
        if output.availableMetadataObjectTypes.contains(.qr) { output.metadataObjectTypes = [.qr] }
        session.commitConfiguration()
    }

    nonisolated func metadataOutput(_: AVCaptureMetadataOutput, didOutput objects: [AVMetadataObject], from _: AVCaptureConnection) {
        guard let text = objects.lazy.compactMap({ ($0 as? AVMetadataMachineReadableCodeObject)?.stringValue }).first else { return }
        MainActor.assumeIsolated {
            // 停止前可能还会识别到几次，只处理第一次
            guard running else { return }
            setRunning(false)
            onScan(text)
        }
    }
}
