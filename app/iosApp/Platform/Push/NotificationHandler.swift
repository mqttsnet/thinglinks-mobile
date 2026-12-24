import Foundation
@preconcurrency import Shared
import UserNotifications

/// 收到通知和点开通知。点开后和链接走同一条路，都交给 `client.pending`
@MainActor
final class NotificationHandler: NSObject, @preconcurrency UNUserNotificationCenterDelegate {
    private let client: ThingLinks

    init(client: ThingLinks) {
        self.client = client
    }

    /// 应用打开着时收到。发给以前那次登录的不弹
    func userNotificationCenter(
        _: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completion: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completion(client.push.isCurrent(bindingId: notification.fields["bindingId"] ?? "") ? [.banner, .list, .sound] : [])
    }

    func userNotificationCenter(
        _: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completion: @escaping () -> Void
    ) {
        if response.actionIdentifier == UNNotificationDefaultActionIdentifier {
            let target = NotificationTarget.companion.of(fields: response.notification.fields)
            client.pending.offer(target: target.map { OpenTargetNotification(notification: $0) } ?? OpenTargetMessages.shared)
        }
        completion()
    }
}

private extension UNNotification {
    /// 推送里的编号，可能写成数字
    var fields: [String: String] {
        request.content.userInfo.reduce(into: [:]) { fields, item in
            guard let name = item.key as? String else { return }
            if item.value is String || item.value is NSNumber { fields[name] = "\(item.value)" }
        }
    }
}
