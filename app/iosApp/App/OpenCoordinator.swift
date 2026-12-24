import Foundation
import Observation
@preconcurrency import Shared

/// 打开扫码、链接和通知的目标。只有这里读 `client.pending.current`。
/// 它属于应用而不是某个页面，换企业重建页面时不受影响，所以不会打开两次
@MainActor
@Observable
final class OpenCoordinator {
    /// 要用户决定的事，取消就不再打开
    struct Question {
        let title: String
        var detail: String?
        let action: LocalizedStringResource
        let confirm: @MainActor () -> Void
    }

    private(set) var question: Question?
    var message: String?
    var toast: String?
    /// 正在确认通知或切换企业
    private(set) var running = false
    /// 有弹出页面时，提示要在弹出页面上显示，否则会被挡住
    var covered = false
    /// 弹出的表单里有没保存的内容
    var unsaved = false

    /// 每次有目标可以打开时加一，当前企业的页面看到后调用 `open`
    private(set) var openings = 0

    private let client: ThingLinks
    private var work: Task<Void, Never>?

    init(client: ThingLinks) {
        self.client = client
    }

    func run() async {
        for await pending in client.pending.current { handle(pending) }
    }

    func accept() {
        let confirm = question?.confirm
        question = nil
        confirm?()
    }

    func cancel() {
        question = nil
        client.pending.clear()
    }

    /// 由当前企业的页面在建好以后调用，这之前没有地方打开。目标一直留在共享逻辑里，退出登录或去了别的企业会自动清掉
    func open(_ show: @escaping @MainActor (Route) -> Void) {
        guard let pending = client.pending.current.value, pending.step == .open else { return }
        switch onEnum(of: pending.target) {
        case let .invitation(target):
            leavePage {
                if self.client.pending.take() != nil { show(.invitation(token: target.code.token)) }
            }
        case .deviceClaim: stop(String(localized: "open.deviceClaim.soon"))
        case .notification, .messages: stop(String(localized: "open.messages.soon"))
        }
    }

    private func handle(_ pending: Pending?) {
        question = nil
        // 添加设备的功能还没有，换企业也没用，登录后直接说明
        if let pending, pending.step != .signIn, pending.target is OpenTargetDeviceClaim {
            return stop(String(localized: "open.deviceClaim.soon"))
        }
        // 切换企业成功后会先走到这一步，这时切换还没有收尾，不能中断
        if pending?.step == .waitAccess { return }
        work?.cancel()
        running = false
        guard let pending else { return }
        switch pending.step {
        case .signIn, .waitAccess: break
        case .confirm: confirm(pending.target)
        case .enterTenant: enterTenant(of: pending.target)
        case .open: openings += 1
        }
    }

    private func confirm(_ target: any OpenTarget) {
        guard let target = target as? OpenTargetNotification else { return client.pending.confirm() }
        start { [client] in
            let result = try await client.checkNotification(target: target.notification)
            try Task.checkCancellation()
            switch result {
            case .mine: client.pending.confirm()
            case .notMine: self.stop(String(localized: "open.notification.notMine"))
            case .unsupported: self.stop(String(localized: "open.messages.soon"))
            }
        }
    }

    private func enterTenant(of target: any OpenTarget) {
        guard let tenant = target.tenantId else { return }
        start { [client] in
            let entry = try await client.tenants.entryTo(id: tenant)
            try Task.checkCancellation()
            let isNotification = target is OpenTargetNotification
            switch entry.step {
            case .none: break
            case .switch where isNotification:
                // 通知已经确认是本人的，直接切换
                self.leavePage { self.enter(entry, announce: true) }
            case .switch, .join:
                // 通知属于已经退出的企业时，不能替用户重新加入
                if isNotification { return self.stop(String(localized: "open.tenant.left")) }
                self.question = Question(
                    title: entry.question,
                    detail: self.unsaved ? String(localized: "open.discard") : nil,
                    action: entry.step == .switch ? "tenant.switch" : "tenant.join.action"
                ) { self.enter(entry, announce: false) }
            case .disabled: self.stop(entry.disabledMessage)
            }
        }
    }

    private func enter(_ entry: TenantEntry, announce: Bool) {
        start { [client] in
            if entry.step == .join {
                try await client.tenants.join(id: entry.id)
            } else {
                try await client.tenants.enter(id: entry.id)
            }
            if announce { self.toast = String(localized: "open.tenant.switched \(entry.displayName)") }
        }
    }

    /// 有没保存的内容时先问用户
    private func leavePage(then go: @escaping @MainActor () -> Void) {
        if unsaved {
            question = Question(title: String(localized: "open.discard"), action: "common.confirm", confirm: go)
        } else {
            go()
        }
    }

    private func stop(_ reason: String) {
        client.pending.clear()
        message = reason
    }

    private func start(_ block: @escaping @MainActor () async throws -> Void) {
        let before = client.pending.current.value
        work?.cancel()
        running = true
        work = Task {
            do {
                try await block()
            } catch {
                // 取消是因为目标换了或者不用打开了，不用提示
                if !Task.isCancelled {
                    // 登录失效时通知要留到重新登录以后，这时步骤已经变了，不能清掉
                    if client.pending.current.value == before { client.pending.clear() }
                    message = error.displayMessage
                }
            }
            if !Task.isCancelled { running = false }
        }
    }
}

private extension TenantEntry {
    var displayName: String { name ?? String(localized: "space.join.otherTenant") }
    var disabledMessage: String { String(localized: "space.join.disabled \(displayName)") }

    var question: String {
        step == .switch ? String(localized: "space.join.switch \(displayName)") : String(localized: "space.join.joinTenant \(displayName)")
    }
}
