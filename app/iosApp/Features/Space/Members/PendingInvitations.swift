import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 还没使用的邀请，可以撤销。一条也没有时不显示
struct PendingInvitations: View {
    let state: LoadState<[SpaceInvitationRecord]>
    let retry: () -> Void
    let revoke: (SpaceInvitationRecord) -> Void

    var body: some View {
        if !isEmpty {
            SectionHeader("space.member.invitations")
            TLCard {
                LoadStateView(state, style: .section, retry: retry) { invitations in
                    ForEach(invitations, id: \.id, content: row)
                }
            }
        }
    }

    private func row(_ invitation: SpaceInvitationRecord) -> some View {
        AdaptiveStack(spacing: TLSize.space3) {
            VStack(alignment: .leading, spacing: TLSize.space1) {
                TLTag(invitation.role.title, tone: invitation.role.tone)
                Text(detail(invitation)).font(.footnote).foregroundStyle(.labelSecondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .accessibilityElement(children: .combine)
            Button("space.invite.revoke.action") { revoke(invitation) }.buttonStyle(.chip)
        }
        .padding(.horizontal, TLSize.space4)
        .padding(.vertical, TLSize.space3)
    }

    private func detail(_ invitation: SpaceInvitationRecord) -> LocalizedStringKey {
        if let inviter = invitation.inviterNickName {
            "space.member.invitation.detail \(inviter) \(ServerTime.text(invitation.expireTime))"
        } else {
            "space.member.invitation.expire \(ServerTime.text(invitation.expireTime))"
        }
    }

    private var isEmpty: Bool {
        if case let .loaded(invitations) = state { invitations.isEmpty } else { false }
    }
}
