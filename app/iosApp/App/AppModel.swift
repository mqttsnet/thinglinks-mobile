import Foundation
import Observation
@preconcurrency import Shared

/// 应用级状态，持有共享逻辑的唯一实例
@MainActor
@Observable
final class AppModel {
    let config: AppConfig
    let client: ThingLinks
    /// 有没有同意当前版本的协议。没有同意时只显示说明页，不发请求
    private(set) var consented: Bool
    private(set) var session: Session?
    private(set) var accessState: any AccessState
    /// 要先换企业才能打开的空间邀请。换企业会重建整个页面，所以放在这里，进入新企业后自动打开。
    /// 只存内存，不写磁盘和日志
    var pendingInvitation: SpaceInvitationCode?

    /// 当前企业里的权限，还没有取得时为 nil
    var access: Access? { (accessState as? AccessStateReady)?.access }

    private let startup: StartupRegistry

    init(config: AppConfig = .fromBundle()) {
        // 先启动日志，后面出错才有记录
        startup = Startup.run(config)
        consented = startup.consented.value.boolValue
        self.config = config
        client = ThingLinks(config: config.client, store: KeychainSessionStore())
        session = client.session.value
        accessState = client.access.state.value
    }

    func agree() {
        startup.agree()
        consented = true
    }

    func observeSession() async {
        for await session in client.session {
            // 退出登录，或者进了别的企业，留着的邀请都不能再打开
            if session == nil || session?.tenantId != self.session?.tenantId, session?.tenantId != pendingInvitation?.tenantId {
                pendingInvitation = nil
            }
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
