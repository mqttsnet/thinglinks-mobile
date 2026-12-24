@preconcurrency import Shared

/// 按界面语言显示服务端的时间（`yyyy-MM-dd HH:mm:ss`），不带秒
enum ServerTime {
    static func text(_ value: String) -> String { AppLanguage.current.dateTime(text: value) }
}
