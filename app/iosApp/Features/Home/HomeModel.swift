import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class HomeModel {
    private(set) var spaces: LoadState<[SpaceSummary]> = .loading

    func load(_ client: ThingLinks) async {
        spaces.restart()
        if let state = await LoadState.result(of: { try await client.spaces.mine() }) { spaces = state }
    }
}
