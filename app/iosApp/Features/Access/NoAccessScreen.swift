import DesignSystem
import SwiftUI

/// 进入企业后没有取得权限，或者没有开通任何功能。这时没有标签页，所以这里要能切换企业和退出登录
struct NoAccessScreen: View {
    let kind: TLStateView.Kind
    var title: String?
    let message: String
    let actionLabel: String
    @Environment(AppModel.self) private var app
    @State private var failure: String?

    var body: some View {
        ListScaffold {
            TLStateView(kind, title: title, message: message, action: (actionLabel, { Task { failure = await app.loadAccess() } }))
                .plainListRow()
            Section {
                NavigationLink("tenant.list.title", value: Route.tenants)
                SignOutButton { await app.signOut() }
            }
        }
        .messageAlert($failure)
    }
}
