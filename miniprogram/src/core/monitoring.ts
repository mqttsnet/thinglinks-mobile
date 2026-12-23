import { log, redact } from './log'

/** 一次错误。文字都已经脱敏 */
export interface CrashReport { type: string, message: string, stack: string, context: Record<string, string> }
/** 崩溃收集的实现。只能在用户同意隐私政策后装上，见 core/startup */
export interface CrashSink { record: (report: CrashReport) => void, setUser: (id: string | undefined) => void }
/** 埋点的实现。只能在用户同意隐私政策后装上，见 core/startup */
export type AnalyticsSink = (event: string, properties: Record<string, string>) => void

const redactAll = (values: Record<string, string>) => Object.fromEntries(Object.entries(values).map(([key, value]) => [key, redact(value)]))

let crashSink: CrashSink | undefined
let user: string | undefined

/** 统一的错误上报入口。没有装上实现时只写日志 */
export const crashReporter = {
  /** 传入 undefined 表示停用 */
  install(sink: CrashSink | undefined) {
    crashSink = sink
    sink?.setUser(user)
  },
  /** 退出登录时传入 undefined */
  setUser(id: string | undefined) {
    user = id
    crashSink?.setUser(id)
  },
  /** 记录已经处理过的错误，不影响用户继续使用 */
  record(error: unknown, context: Record<string, string> = {}) {
    log.error('crash', '记录错误', error)
    const { name, message, stack = '' } = error instanceof Error ? error : { name: 'Unknown', message: String(error) }
    crashSink?.record({ type: name, message: redact(message), stack: redact(stack), context: redactAll(context) })
  },
}

const NAME = /^[a-z][a-z0-9_]{0,39}$/
let analyticsSink: AnalyticsSink | undefined

/** 统一的埋点入口。没有装上实现时直接丢弃，不缓存 */
export const analytics = {
  install(sink: AnalyticsSink | undefined) {
    analyticsSink = sink
  },
  /** 事件名和属性名只能用小写字母、数字和下划线，不合规的丢弃并记日志 */
  track(event: string, properties: Record<string, string> = {}) {
    const invalid = [...Object.keys(properties), event].filter(name => !NAME.test(name))
    if (invalid.length) log.warn('analytics', `名称不合规：${invalid.join(', ')}`)
    else analyticsSink?.(event, redactAll(properties))
  },
  screen: (name: string) => analytics.track('screen_view', { screen: name }),
}
