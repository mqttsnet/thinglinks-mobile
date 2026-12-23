@preconcurrency import Shared

/// 启动时要做的事都在这里登记。第三方组件不能在别处初始化，否则会早于用户同意
@MainActor
enum Startup {
    static func run(_ config: AppConfig) -> StartupRegistry {
        let registry = StartupRegistry(store: DefaultsConsentStore(), policyVersion: config.policyVersion)
        registry.register(name: "log", phase: .always) {
            Log.shared.minimum = config.environment == .prod ? .info : .debug
            Log.shared.sink = SystemLogSink()
            UncaughtExceptions.report()
        }
        // 接入崩溃收集、埋点、推送时在这里登记，用户同意后才会执行。例如：
        // registry.register(name: "crash", phase: .afterConsent) {
        //     CrashReporter.shared.install(sink: VendorCrashSink())
        // }
        registry.start()
        return registry
    }
}
