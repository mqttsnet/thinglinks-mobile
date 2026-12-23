import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 扫描空间邀请二维码
struct ScanScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(\.openURL) private var openURL
    @Environment(\.scenePhase) private var scenePhase
    @State private var camera = CameraAccess.asking
    @State private var flow = InvitationFlow()
    @State private var visible = false

    var body: some View {
        content
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color.surfacePage)
            .navigationTitle("scan.title")
            .navigationBarTitleDisplayMode(.inline)
            .task { camera = await CameraAccess.request() }
            .onAppear { visible = true }
            .onDisappear { visible = false }
            .onChange(of: scenePhase) { _, phase in
                // 可能刚从系统设置里打开了权限
                if phase == .active { Task { camera = await CameraAccess.request() } }
            }
            .invitationAlerts(flow)
    }

    @ViewBuilder
    private var content: some View {
        switch camera {
        case .asking: ProgressView()
        case .granted: scanner
        case .denied:
            blocked(
                title: "scan.denied.title",
                message: hasTenant ? "scan.denied.message" : "scan.denied.message.noTenant"
            ) {
                TLButton(String(localized: "common.settings"), fullWidth: true) {
                    if let url = URL(string: UIApplication.openSettingsURLString) { openURL(url) }
                }
                if hasTenant { TLButton(String(localized: "scan.manual"), variant: .secondary, fullWidth: true, press: enterManually) }
            }
        case .unsupported:
            blocked(title: hasTenant ? "scan.unsupported" : "scan.unsupported.noTenant", message: nil) {
                if hasTenant { TLButton(String(localized: "scan.manual"), fullWidth: true, press: enterManually) }
            }
        }
    }

    private var scanner: some View {
        QRScannerView(running: visible && scenePhase == .active && !flow.busy, onScan: handle)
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
                    if flow.submit.running { ProgressView().tint(Color.brandOn) }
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

    private func blocked(title: LocalizedStringKey, message: LocalizedStringKey?, @ViewBuilder actions: () -> some View) -> some View {
        ScrollView {
            TLCard {
                VStack(spacing: TLSize.space3) {
                    IconBadge(.scan)
                    Text(title).font(.headline)
                    if let message { Text(message).font(.subheadline).foregroundStyle(.labelSecondary) }
                    actions()
                }
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)
                .padding(TLSize.space5)
            }
            .padding(TLSize.space4)
        }
    }

    /// 只有邀请码时不知道是哪家企业的，所以没有企业时只能扫码
    private var hasTenant: Bool { app.session?.tenantId != nil }

    private func enterManually() {
        navigator.path.append(.joinSpace)
    }

    private func handle(_ text: String) {
        guard let code = SpaceInvitationCode.companion.parse(text: text) else {
            flow.submit.message = String(localized: "scan.invalid")
            return
        }
        Task { if await flow.check(app.client, code) { navigator.path.append(.invitation(token: code.token)) } }
    }
}
