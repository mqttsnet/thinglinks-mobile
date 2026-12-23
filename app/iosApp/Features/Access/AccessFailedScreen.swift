import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 进入企业后没有取得权限。这时没有标签页，所以这里要能切换企业和退出登录
struct AccessFailedScreen: View {
    let error: ApiException
    @Environment(AppModel.self) private var app

    var body: some View {
        ListScaffold {
            TLStateView(error.stateKind, message: error.message, action: (String(localized: "common.retry"), { Task { await app.loadAccess() } }))
                .plainListRow()
            Section {
                NavigationLink("tenant.list.title", value: Route.tenants)
                SignOutButton { await app.signOut() }
            }
        }
    }
}
