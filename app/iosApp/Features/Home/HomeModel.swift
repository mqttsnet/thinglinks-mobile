import Observation
@preconcurrency import Shared

@MainActor
@Observable
final class HomeModel {
    private(set) var spaces: LoadState<[SpaceSummary]> = .loading

    func load(_ client: ThingLinks) async {
        spaces = .loading
        do {
            spaces = .loaded(try await client.spaces.mine())
        } catch is CancellationError {
            return
        } catch {
            spaces = .failure(error)
        }
    }
}
