@preconcurrency import Shared
import UIKit
import UserNotifications

/// 应用代理。应用状态放在这里：点通知启动时，系统先调用它，这时界面还没有创建
@MainActor
final class AppDelegate: NSObject, UIApplicationDelegate {
    let model: AppModel
    private lazy var notifications = NotificationHandler(client: model.client)

    override init() {
        #if DEBUG
        LaunchOptions.resetIfNeeded()
        #endif
        model = AppModel()
        super.init()
    }

    func application(_: UIApplication, didFinishLaunchingWithOptions _: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        let center = UNUserNotificationCenter.current()
        // 要在启动完成之前设置，否则收不到启动应用的那次点击
        center.delegate = notifications
        // 以后给通知加操作按钮时，写在对应的类别里
        center.setNotificationCategories(Set(NotificationType.allCases.map {
            UNNotificationCategory(identifier: $0.code, actions: [], intentIdentifiers: [])
        }))
        return true
    }

    #if TL_PUSH
    func application(_: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken token: Data) {
        PushTokens.received(token)
    }

    func application(_: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: any Error) {
        PushTokens.failed(error)
    }
    #endif
}
