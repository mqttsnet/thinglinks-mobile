import Foundation
import Observation
@preconcurrency import Shared
import SwiftUI

/// 得到空间邀请后，先看它属于哪家企业。扫码和手动输入共用
@MainActor
@Observable
final class InvitationFlow {
    /// 要先切换或加入的企业，等用户确认
    fileprivate(set) var confirming: TenantEntry?
    private var code: SpaceInvitationCode?
    let submit = SubmitState()

    /// 正在处理，或者有提示等用户看，这时不要继续扫码
    var busy: Bool { submit.running || confirming != nil || submit.message != nil }

    /// 就是当前企业的邀请时返回 true，可以直接预览
    func check(_ client: ThingLinks, _ code: SpaceInvitationCode) async -> Bool {
        var ready = false
        await submit.run {
            let entry = try await client.tenants.entryTo(id: code.tenantId)
            switch entry.step {
            case .none: ready = true
            case .switch, .join:
                self.code = code
                confirming = entry
            case .disabled: submit.message = String(localized: "space.join.disabled \(entry.displayName)")
            }
        }
        return ready
    }

    /// 换企业后根页面会重建，邀请先存到应用级状态，进入新企业后自动打开预览
    fileprivate func enter(_ entry: TenantEntry, app: AppModel) async {
        app.pendingInvitation = code
        let done = await submit.run {
            if entry.step == .switch {
                try await app.client.tenants.enter(id: entry.id)
            } else {
                try await app.client.tenants.join(id: entry.id)
            }
        }
        if !done { app.pendingInvitation = nil }
    }
}

private extension TenantEntry {
    var displayName: String { name ?? String(localized: "space.join.otherTenant") }

    var question: String {
        step == .switch ? String(localized: "space.join.switch \(displayName)") : String(localized: "space.join.joinTenant \(displayName)")
    }
}

private struct InvitationAlerts: ViewModifier {
    @Bindable var flow: InvitationFlow
    @Environment(AppModel.self) private var app

    func body(content: Content) -> some View {
        content
            .alert(
                flow.confirming?.question ?? "",
                isPresented: Binding { flow.confirming != nil } set: { if !$0 { flow.confirming = nil } },
                presenting: flow.confirming
            ) { entry in
                Button("common.cancel", role: .cancel) {}
                Button(entry.step == .switch ? "tenant.switch" : "tenant.join.action") {
                    Task { await flow.enter(entry, app: app) }
                }
            }
            .messageAlert(Bindable(flow.submit).message)
    }
}

extension View {
    func invitationAlerts(_ flow: InvitationFlow) -> some View { modifier(InvitationAlerts(flow: flow)) }
}
