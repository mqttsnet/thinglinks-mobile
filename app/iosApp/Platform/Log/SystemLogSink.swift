import Foundation
import os
@preconcurrency import Shared

/// 写到系统日志，用“控制台”应用查看。可能在任何线程调用
final class SystemLogSink: LogSink {
    private let subsystem = Bundle.main.bundleIdentifier ?? "ThingLinks"

    func write(level: LogLevel, tag: String, message: String) {
        let logger = Logger(subsystem: subsystem, category: tag)
        // 收到的内容已经脱敏，标成公开才能在正式包的日志里看到
        switch level {
        case .debug: logger.debug("\(message, privacy: .public)")
        case .info: logger.info("\(message, privacy: .public)")
        case .warn: logger.warning("\(message, privacy: .public)")
        case .error: logger.error("\(message, privacy: .public)")
        }
    }
}
