import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class SpaceInviteModel {
    // 改了选项后，之前的邀请码和界面上的选项对不上，不再显示
    var admin = false { didSet { invitation = nil } }
    var minutes: Int32 = 30 { didSet { invitation = nil } }
    private(set) var invitation: SpaceInvitation?
    let submit = SubmitState()

    func create(_ client: ThingLinks, id: String) async {
        await submit.run { invitation = try await client.spaces.invite(id: id, admin: admin, minutes: minutes) }
    }
}
