import Foundation
import Observation
@preconcurrency import Shared

/// 刚生成的邀请。什么时候失效按本机时间算，不解析服务端时间
struct InvitationTicket {
    let invitation: SpaceInvitation
    let createdAt: Date
    let minutes: Int

    func isExpired(at now: Date) -> Bool { now >= createdAt.addingTimeInterval(Double(minutes) * 60) }
}

@MainActor
@Observable
final class SpaceInviteModel {
    // 改了选项后，之前的邀请和界面上的选项对不上，不再显示。没有用掉的可以在成员页撤销
    var admin = false { didSet { ticket = nil } }
    var minutes = 30 { didSet { ticket = nil } }
    private(set) var ticket: InvitationTicket?
    let space: SpaceModel

    init(space: String) {
        self.space = SpaceModel(id: space)
    }

    func create(_ client: ThingLinks) async {
        // 从发出请求时算起，宁可早一点失效
        let start = Date.now
        await space.perform(client) {
            let invitation = try await client.spaces.invite(id: space.id, admin: admin, minutes: Int32(minutes))
            ticket = InvitationTicket(invitation: invitation, createdAt: start, minutes: minutes)
        }
    }

    /// 撤销成功时返回 true
    func revoke(_ client: ThingLinks) async -> Bool {
        guard let id = ticket?.invitation.id else { return false }
        let done = await space.perform(client) { try await client.spaces.revokeInvitation(id: space.id, invitationId: id) }
        if done { ticket = nil }
        return done
    }
}
