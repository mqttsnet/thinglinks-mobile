import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 加入空间前确认空间、邀请人和角色。不需要任何资源权限
struct SpaceInvitationScreen: View {
    let token: String

    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(HomeSpace.self) private var homeSpace
    @State private var preview: LoadState<SpaceInvitationPreview> = .loading
    @State private var submit = SubmitState()

    var body: some View {
        ScreenScaffold(title: "space.join.action") {
            LoadStateView(preview, retry: { Task { await load() } }) { preview in
                TLCard {
                    VStack(spacing: TLSize.space3) {
                        SpaceThumb()
                        Text(preview.spaceName).font(.title3.bold()).multilineTextAlignment(.center).accessibilityAddTraits(.isHeader)
                    }
                    .padding(TLSize.space5)
                    if let inviter = preview.inviterNickName { InfoRow("space.join.preview.inviter", value: inviter) }
                    InfoRow("space.join.preview.role", value: preview.role.title)
                    InfoRow("space.join.preview.expire", value: preview.expireTime)
                    TLButton(String(localized: "space.join.action"), loading: submit.running, fullWidth: true) { join(preview) }
                        .padding(TLSize.space4)
                }
            }
        }
        .task { await load() }
        .onDisappear {
            // 换企业后权限刚取得时页面可能重建一次，这时路径还在，邀请要留着
            if !navigator.path.contains(.invitation(token: token)) { app.pendingInvitation = nil }
        }
        .messageAlert($submit.message)
    }

    private func join(_ preview: SpaceInvitationPreview) {
        Task {
            var joined: String?
            await submit.run { joined = try await app.client.spaces.acceptInvitation(token: token) }
            guard let joined else { return }
            homeSpace.show(joined)
            navigator.toast = String(localized: "space.join.done \(preview.spaceName)")
            // 没有首页和空间的权限时打不开详情，只提示已经加入
            let readable = app.access.map { $0.has(resource: .home) || $0.has(resource: .space) } ?? false
            navigator.finishJoining(with: readable ? .space(id: joined) : nil)
        }
    }

    private func load() async {
        preview.restart()
        if let state = await LoadState.result(of: { try await app.client.spaces.previewInvitation(token: token) }) { preview = state }
    }
}
