import DesignSystem
@preconcurrency import Shared
import SwiftUI

/// 进入企业后没有取得权限。这时没有标签页，所以这里要能切换企业和退出登录
struct AccessFailedScreen: View {
    let error: ApiException
    @Environment(AppModel.self) private var app
    @Environment(Navigator.self) private var navigator

    var body: some View {
        ScreenScaffold(title: Text(verbatim: "")) {
            TLCard {
                TLStateView(error.stateKind, message: error.message, action: (String(localized: "common.retry"), { Task { await app.loadAccess() } }))
            }
            TLCard {
                TLListRow(String(localized: "tenant.list.title"), press: { navigator.path.append(.tenants) }) { IconBadge(.building) }
            }
            SignOutButton { await app.signOut() }
        }
        .onChange(of: app.network.recoveries) { Task { await app.loadAccess() } }
    }
}
