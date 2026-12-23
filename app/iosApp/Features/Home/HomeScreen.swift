import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct HomeScreen: View {
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator
    @State private var model = HomeModel()

    var body: some View {
        ScreenScaffold(title: "tab.home") {
            LoadStateView(model.spaces, retry: load) { spaces in
                if spaces.isEmpty {
                    TLStateView(.empty, title: String(localized: "home.space.empty"))
                } else {
                    TLCard {
                        ForEach(spaces, id: \.id) { space in
                            TLListRow(
                                space.spaceName,
                                detail: String(localized: "home.space.detail \(Int(space.deviceCount)) \(Int(space.memberCount))"),
                                press: { navigator.path.append(.space(id: space.id)) }
                            )
                        }
                    }
                }
            }
        }
        .toolbar {
            Menu {
                if app.access?.has(resource: .spaceAdd) == true {
                    Button("space.create.title") { navigator.sheet = .createSpace }
                }
                Button("space.join.title") { navigator.sheet = .joinSpace }
            } label: {
                Label { Text("home.space.add") } icon: { TLIcon.plus.image }
            }
        }
        // 从详情返回时也会重新执行，空间可能已经改名、退出或删除
        .task { await model.load(app.client) }
        .refreshable { await model.load(app.client) }
        .onChange(of: navigator.sheet) { _, sheet in
            if sheet == nil, navigator.path.isEmpty { load() }
        }
    }

    private func load() {
        Task { await model.load(app.client) }
    }
}
