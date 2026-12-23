import Foundation
import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class SpaceJoinModel {
    var token = ""
    let submit = SubmitState()

    var canSubmit: Bool { !token.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    /// 返回加入的空间编号，失败时为 nil
    func join(_ client: ThingLinks) async -> String? {
        var space: String?
        await submit.run { space = try await client.spaces.acceptInvitation(token: token) }
        return space
    }
}
