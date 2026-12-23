import DesignSystem
import SwiftUI

/// 用到时才申请权限，允许后显示内容。用途由系统弹窗说明，文字在 `Info.plist` 里
struct PermissionGate<Content: View>: View {
    let permission: SystemPermission
    let texts: PermissionTexts
    /// 没有这项权限时的其他做法
    var fallback: (label: String, press: () -> Void)?
    @ViewBuilder let content: Content
    @Environment(\.scenePhase) private var scenePhase
    @State private var status: PermissionStatus?

    var body: some View {
        Group {
            switch status {
            case nil: ProgressView()
            case .granted, .limited: content
            case .denied, .blocked: PermissionNotice(texts: texts, blocked: true, fallback: fallback)
            case .unsupported: PermissionNotice(texts: texts, blocked: false, fallback: fallback)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .task { status = await PermissionManager.request(permission) }
        .onChange(of: scenePhase) { _, phase in
            // 可能刚从系统设置里打开了权限
            if phase == .active { Task { status = await PermissionManager.request(permission) } }
        }
    }
}

struct PermissionTexts {
    let icon: TLIcon
    let deniedTitle: LocalizedStringKey
    let deniedMessage: LocalizedStringKey
    let unsupported: LocalizedStringKey
}

private struct PermissionNotice: View {
    let texts: PermissionTexts
    /// 可以去系统设置里打开
    let blocked: Bool
    let fallback: (label: String, press: () -> Void)?

    var body: some View {
        ScrollView {
            TLCard {
                VStack(spacing: TLSize.space3) {
                    IconBadge(texts.icon)
                    Text(blocked ? texts.deniedTitle : texts.unsupported).font(.headline)
                    if blocked {
                        Text(texts.deniedMessage).font(.subheadline).foregroundStyle(.labelSecondary)
                        TLButton(String(localized: "common.settings"), fullWidth: true, press: PermissionManager.openSettings)
                    }
                    if let fallback {
                        TLButton(fallback.label, variant: blocked ? .secondary : .primary, fullWidth: true, press: fallback.press)
                    }
                }
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)
                .padding(TLSize.space5)
            }
            .padding(TLSize.space4)
        }
    }
}

#Preview("被拒绝") { PermissionNotice(texts: .preview, blocked: true, fallback: ("输入邀请码", {})).background(Color.surfacePage) }
#Preview("不支持") { PermissionNotice(texts: .preview, blocked: false, fallback: ("输入邀请码", {})).background(Color.surfacePage) }

private extension PermissionTexts {
    static var preview: PermissionTexts {
        PermissionTexts(icon: .scan, deniedTitle: "scan.denied.title", deniedMessage: "scan.denied.message", unsupported: "scan.unsupported")
    }
}
