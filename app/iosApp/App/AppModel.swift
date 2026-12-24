import Foundation
import Observation
@preconcurrency import Shared

/// 应用级状态，持有共享逻辑的唯一实例
@MainActor
@Observable
final class AppModel {
    let config: AppConfig
    let language = LanguageModel()
    let client: ThingLinks
    /// 有没有同意当前版本的协议。没有同意时只显示说明页，不发请求
    private(set) var consented: Bool
    private(set) var session: Session?
    private(set) var accessState: any AccessState
    let opener: OpenCoordinator
    let network = NetworkStatus()
    let updates: UpdateModel
    let capabilities = PlatformCapabilities()

    /// 当前企业里的权限，还没有取得时为 nil。页面里用环境里的 `access`
    var access: Access? { (accessState as? AccessStateReady)?.access }

    /// “我的”里的入口，由平台配置
    var entries: [MenuItem] { (accessState as? AccessStateReady)?.menus.entries.compactMap(MenuItem.init) ?? [] }

    /// 有没有首页。没有时，“在首页显示”和“常用设备”没有意义
    var hasHome: Bool { (accessState as? AccessStateReady)?.menus.tabs.contains { $0.resource == .home } ?? false }

    private let startup: StartupRegistry

    init(config: AppConfig = .fromBundle()) {
        // 先启动日志，后面出错才有记录
        startup = Startup.run(config)
        consented = startup.consented.value.boolValue
        self.config = config
        client = ThingLinks(
            config: config.client,
            store: KeychainSessionStore(),
            services: PlatformServices(cache: FileCacheStore(), realtime: nil, notifications: nil, push: nil)
        )
        opener = OpenCoordinator(client: client)
        updates = UpdateModel(config: config)
        session = client.session.value
        accessState = client.access.state.value
    }

    func agree() {
        startup.agree()
        consented = true
    }

    /// 链接里的内容不能相信，只取认识的编号。同意隐私政策之前也先收下，等根页面来处理
    func open(_ link: URL) {
        if let target = OpenTargetCompanion.shared.parse(text: link.absoluteString) {
            client.pending.offer(target: target)
        } else {
            Log.shared.info(tag: "open", message: "不认识的链接")
        }
    }

    func observeSession() async {
        for await session in client.session {
            self.session = session
        }
    }

    func observeAccess() async {
        for await state in client.access.state { accessState = state }
    }

    /// 一直运行，切换企业和收到没有权限时由共享逻辑重新获取
    func keepAccessUpdated() async {
        try? await client.access.keepUpdated()
    }

    /// 在前台时一直运行，断线后自动重连。没有配置实时通道时什么也不做
    func keepRealtime() async {
        try? await client.realtime.run()
    }

    /// 登录后一直运行，把这台手机登记到平台。没有编译推送时立即返回
    func keepPushRegistered() async {
        try? await client.push.run()
    }

    /// 补上断网退出登录时没做完的推送解绑
    func retryUnbind() async {
        try? await client.push.retryUnbind()
    }

    /// 已有结果时失败了界面不会变，返回原因由页面提示
    @discardableResult
    func loadAccess() async -> String? {
        let error = try? await client.access.load()
        return access == nil ? nil : error?.message
    }

    func signOut() async {
        try? await client.auth.signOut()
    }
}
