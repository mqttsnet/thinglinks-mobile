import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 扫描二维码。认识的交给 `OpenCoordinator` 打开，自己关掉
struct ScanScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.scenePhase) private var scenePhase
    @State private var scanned: (any OpenTarget)?
    @State private var message: String?
    @State private var visible = false

    var body: some View {
        PermissionGate(permission: .camera, texts: texts, fallback: manual) { scanner }
            .background(Color.surfacePage)
            .navigationTitle("scan.title")
            .navigationBarTitleDisplayMode(.inline)
            .onAppear { visible = true }
            .onDisappear {
                visible = false
                // 等自己关掉后再打开，同时关页面和开页面会乱
                if let scanned { app.client.pending.offer(target: scanned) }
            }
            .dialog(message: $message)
    }

    private var texts: PermissionTexts {
        PermissionTexts(
            icon: .scan,
            deniedTitle: "scan.denied.title",
            deniedMessage: hasTenant ? "scan.denied.message" : "scan.denied.message.noTenant",
            unsupported: hasTenant ? "scan.unsupported" : "scan.unsupported.noTenant"
        )
    }

    private var manual: (label: String, press: () -> Void)? {
        guard hasTenant else { return nil }
        return (String(localized: "scan.manual"), { enterManually() })
    }

    private var scanner: some View {
        QRScannerView(running: visible && scenePhase == .active && scanned == nil && message == nil, onScan: handle)
            .ignoresSafeArea(edges: .bottom)
            .accessibilityElement()
            .accessibilityLabel("scan.hint")
            .overlay {
                RoundedRectangle(cornerRadius: TLSize.radiusL, style: .continuous)
                    .strokeBorder(Color.brandOn, lineWidth: 2)
                    .aspectRatio(1, contentMode: .fit)
                    .frame(maxWidth: 260)
                    .padding(TLSize.space6)
                    .allowsHitTesting(false)
            }
            .overlay(alignment: .bottom) {
                VStack(spacing: TLSize.space3) {
                    Text("scan.hint")
                        .font(.subheadline)
                        .foregroundStyle(Color.brandOn)
                        .padding(.horizontal, TLSize.space4)
                        .padding(.vertical, TLSize.space2)
                        .background(.black.opacity(0.6), in: .capsule)
                        .accessibilityHidden(true)
                    if hasTenant { TLButton(String(localized: "scan.manual"), variant: .secondary, press: enterManually) }
                }
                .padding(TLSize.space6)
            }
    }

    /// 只有邀请码时不知道是哪家企业的，所以没有企业时只能扫码
    private var hasTenant: Bool { app.session?.tenantId != nil }

    private func enterManually() {
        navigator.path.append(.joinSpace)
    }

    private func handle(_ text: String) {
        guard let target = OpenTargetCompanion.shared.parse(text: text) else {
            message = String(localized: "scan.invalid")
            return
        }
        scanned = target
        navigator.path.removeAll { $0 == .scan }
    }
}
