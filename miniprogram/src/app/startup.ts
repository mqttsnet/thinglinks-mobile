import { appConfig } from '@/config'
import { installLog } from '@/core/log'
import { createStartupRegistry } from '@/core/startup'
import { createLogSink } from '@/platform/log-sink'

const KEY = 'thinglinks.privacyConsent'

/** 启动时要做的事都登记在这里 */
export const startup = createStartupRegistry({
  load: () => uni.getStorageSync(KEY) || undefined,
  save: version => uni.setStorageSync(KEY, version),
}, appConfig.policyVersion)

startup.register('local-log', 'always', () => installLog(createLogSink(), appConfig.environment === 'prod' ? 'info' : 'debug'))

// 崩溃收集、埋点、推送等第三方组件，以及会读取设备信息的能力，都要等用户同意隐私政策，例如：
// startup.register('crash', 'after-consent', () => crashReporter.install(createCrashSink()))
