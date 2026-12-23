import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct SpaceListScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @Environment(HomeSpace.self) private var homeSpace
    @State private var spaces: LoadState<[SpaceSummary]> = .loading

    var body: some View {
        ScreenScaffold(title: "space.list.title") {
            LoadStateView(spaces, retry: { Task { await load() } }) { spaces in
                if spaces.isEmpty { TLStateView(.empty, title: String(localized: "home.space.empty")) }
                ForEach(spaces, id: \.id) { space in
                    SpaceCard(space: space, onHome: space.id == homeSpace.id) { navigator.path.append(.space(id: space.id)) }
                }
            }
        } bottom: {
            if app.access?.has(resource: .spaceAdd) == true {
                TLButton(String(localized: "space.create.title"), fullWidth: true) { navigator.sheet = .createSpace }
            }
        }
        .toolbar {
            Button { navigator.path.append(.scan) } label: {
                Label { Text("scan.title") } icon: { TLIcon.scan.image }
            }
        }
        .reloads(load)
    }

    private func load() async {
        spaces.restart()
        guard let state = await LoadState.result(of: { try await app.client.spaces.mine() }) else { return }
        spaces = state
        // 首页还没有打开过时，也要标出它会显示哪一个
        if case let .loaded(spaces) = state { _ = homeSpace.resolve(in: spaces.map(\.id)) }
    }
}
