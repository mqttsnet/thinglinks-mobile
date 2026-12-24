import DesignSystem
import SwiftUI

/// 最外层先看有没有同意隐私政策，同意之前不发任何请求
struct RootView: View {
    @Environment(AppModel.self) private var app
    @Environment(\.openURL) private var openURL
    @Environment(\.scenePhase) private var scenePhase

    var body: some View {
        content.environment(\.locale, app.language.locale)
    }

    @ViewBuilder
    private var content: some View {
        if !app.consented {
            PrivacyScreen(terms: app.config.terms, policy: app.config.policy, agree: app.agree)
        } else if let policy = app.updates.required {
            UpdateScreen(policy: policy) { openURL(app.updates.address) }
        } else {
            SessionView()
                .toast(Bindable(app.opener).toast)
                .appPrompts()
                .task { await app.observeSession() }
                .task { await app.observeAccess() }
                .task { await app.keepAccessUpdated() }
                .task { await app.opener.run() }
                .task { await app.network.run() }
                .task(id: app.session != nil) { if app.session != nil { await app.keepPushRegistered() } }
                // 启动时执行一次，以后每次网络恢复再执行
                .task(id: app.network.recoveries) { await app.retryUnbind() }
                .task(id: scenePhase) { if scenePhase == .active { await app.updates.check() } }
                // 退到后台时断开，下拉通知中心这类短暂离开不断
                .task(id: scenePhase == .background) {
                    if scenePhase != .background { await app.keepRealtime() }
                }
        }
    }
}

/// 按登录态决定显示什么。登录、切换企业和退出后都由这里切换，页面不用自己跳转
private struct SessionView: View {
    @Environment(AppModel.self) private var app

    var body: some View {
        if let session = app.session {
            if let tenant = session.tenantId {
                // 换企业时重建整个页面，不留上一家企业的数据
                TenantRootView(tenant: tenant, client: app.client).id(tenant)
            } else {
                NavigationHost { NoTenantScreen() }
            }
        } else {
            SignInScreen()
        }
    }
}
