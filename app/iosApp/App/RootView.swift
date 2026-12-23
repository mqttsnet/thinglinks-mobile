import SwiftUI

/// 按登录态决定显示什么。登录、切换企业和退出后都由这里切换，页面不用自己跳转
struct RootView: View {
    @Environment(AppModel.self) private var app

    var body: some View {
        if let session = app.session {
            if let tenant = session.tenantId {
                // 换企业时重建整个页面，不留上一家企业的数据
                TenantRootView(tenant: tenant).id(tenant)
            } else {
                NavigationHost { NoTenantScreen() }
            }
        } else {
            SignInScreen()
        }
    }
}
