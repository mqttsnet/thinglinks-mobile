import DesignSystem
@preconcurrency import Shared
import SwiftUI

struct HomeScreen: View {
    @Environment(AppModel.self) private var app
    @State private var model = HomeModel()
    @State private var attempt = 0

    var body: some View {
        ScreenScaffold(title: "tab.home") {
            if let session = app.session {
                if let tenant = session.tenantId {
                    // 切换企业或重试时重新加载
                    spaces.task(id: "\(tenant)-\(attempt)") { await model.load(app.client) }
                } else {
                    TLStateView(.empty, title: String(localized: "home.noTenant.title"), message: String(localized: "home.noTenant.message"))
                }
            } else {
                TLStateView(.signedOut, message: String(localized: "home.signedOut.message"))
            }
        }
    }

    @ViewBuilder
    private var spaces: some View {
        switch model.spaces {
        case .loading:
            TLStateView(.loading)
        case let .failed(kind, message):
            TLStateView(kind, message: message, action: (String(localized: "common.retry"), { attempt += 1 }))
        case let .loaded(spaces) where spaces.isEmpty:
            TLStateView(.empty, title: String(localized: "home.space.empty"))
        case let .loaded(spaces):
            TLCard {
                ForEach(spaces, id: \.id) { space in
                    TLListRow(space.spaceName, detail: String(localized: "home.space.detail \(Int(space.deviceCount)) \(Int(space.memberCount))"))
                }
            }
        }
    }
}
