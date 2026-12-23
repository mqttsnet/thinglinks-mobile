import Foundation
@preconcurrency import Shared

extension CrashReporter {
    /// 记录 Swift 里捕获的错误。Kotlin 抛出的保留原来的类型和堆栈
    func record(_ error: any Error, context: [String: String] = [:]) {
        let original = (error as NSError).userInfo["KotlinException"] as? KotlinThrowable
        record(error: original ?? KotlinException(message: String(describing: error)), context: context)
    }
}

/// 没有捕获的 Objective-C 异常。Swift 的运行时错误（例如数组越界）不经过这里，要靠第三方崩溃收集
enum UncaughtExceptions {
    /// 只记录，不拦截，应用仍然正常崩溃
    static func report() {
        NSSetUncaughtExceptionHandler { exception in
            CrashReporter.shared.record(
                type: exception.name.rawValue,
                message: exception.reason ?? "",
                stack: exception.callStackSymbols.joined(separator: "\n"),
                context: [:],
                fatal: true
            )
        }
    }
}
