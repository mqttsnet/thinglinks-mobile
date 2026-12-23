import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class SpaceDetailModel {
    struct Content {
        let space: SpaceDetail
        /// 我自己，不能对自己做成员管理
        let userId: String
    }

    private(set) var content: LoadState<Content> = .loading
    /// 空间不存在或者我已经不是成员，说明后要回到空间列表
    var gone: String?
    let submit = SubmitState()

    private let id: String
    private var userId: String?

    init(id: String) {
        self.id = id
    }

    func load(_ client: ThingLinks) async {
        content.restart()
        do {
            let userId = if let userId { userId } else { try await client.users.me().id }
            self.userId = userId
            content = .loaded(Content(space: try await client.spaces.detail(id: id), userId: userId))
        } catch is CancellationError {
            return
        } catch {
            if error.apiException?.spaceError == .gone { gone = error.displayMessage }
            content = .failure(error)
        }
    }

    func setAdmin(_ client: ThingLinks, member: SpaceMember, admin: Bool) async {
        if await perform(client, { try await client.spaces.setAdmin(id: self.id, userId: member.userId, admin: admin) }) { await load(client) }
    }

    func remove(_ client: ThingLinks, member: SpaceMember) async {
        if await perform(client, { try await client.spaces.removeMember(id: self.id, userId: member.userId) }) { await load(client) }
    }

    func leave(_ client: ThingLinks) async -> Bool {
        await perform(client) { try await client.spaces.leave(id: self.id) }
    }

    func delete(_ client: ThingLinks) async -> Bool {
        await perform(client) { try await client.spaces.delete(id: self.id) }
    }

    private func perform(_ client: ThingLinks, _ work: @MainActor () async throws -> Void) async -> Bool {
        var failure: SpaceError?
        let done = await submit.run {
            do { try await work() } catch {
                failure = error.apiException?.spaceError
                // 空间已经不在时换成 gone 的提示，确认后返回列表
                if failure == .gone { gone = error.displayMessage } else { throw error }
            }
        }
        // 角色刚被调整过，刷新后按新的角色显示操作
        if failure == .role { await load(client) }
        return done && failure == nil
    }
}
