import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 邀请二维码。过了有效期盖上“已失效”
struct InvitationCard: View {
    let space: String
    let role: SpaceRole
    let ticket: InvitationTicket
    let again: () -> Void
    let copy: () -> Void
    let revoke: () -> Void

    var body: some View {
        TimelineView(.periodic(from: .now, by: 1)) { context in
            card(expired: ticket.isExpired(at: context.date))
        }
    }

    private func card(expired: Bool) -> some View {
        TLCard {
            VStack(spacing: TLSize.space3) {
                VStack(spacing: TLSize.space1) {
                    Text(space).font(.headline)
                    Text("space.invite.scanHint \(role.title)").font(.footnote).foregroundStyle(.labelSecondary)
                }
                TLQRCode(ticket.invitation.qrContent, label: String(localized: "space.invite.qrCode"))
                    .frame(maxWidth: 240)
                    .overlay { if expired { cover } }
                if expired {
                    TLButton(String(localized: "space.invite.again"), fullWidth: true, press: again)
                } else {
                    Text("space.member.invitation.expire \(ticket.invitation.expireTime)").font(.footnote).foregroundStyle(.labelSecondary)
                    AdaptiveStack(spacing: TLSize.space3) {
                        TLButton(String(localized: "space.invite.copyCode"), variant: .secondary, fullWidth: true, press: copy)
                        TLButton(String(localized: "space.invite.revoke"), variant: .danger, fullWidth: true, press: revoke)
                    }
                }
            }
            .multilineTextAlignment(.center)
            .padding(TLSize.space4)
        }
    }

    private var cover: some View {
        Text("space.invite.expired")
            .font(.headline)
            .foregroundStyle(Color.textPrimary)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color.surfaceCard.opacity(0.94), in: .rect(cornerRadius: TLSize.radiusS, style: .continuous))
    }
}
