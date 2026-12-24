export type LogLevel = 'debug' | 'info' | 'warn' | 'error'
/** 日志写到哪里。收到的内容已经脱敏 */
export type LogSink = (level: LogLevel, tag: string, message: string) => void

// iOS 16.4 以前不支持正则的“向前查看”，写了整个小程序都打不开，所以不用
const SECRET_NAME = String.raw`[\w-]*(?:token|password|passwd|secret|authorization|sms_?code|auth_?code|phone_?code|ticket)`
const QUOTE = String.raw`((?:\\?["'])?)`
const CLAIM_PART = '[2-9A-HJKMNP-Z]{4}'

const RULES: [RegExp, string][] = [
  // token=…、"password":"…"、Authorization: Basic …
  [new RegExp(String.raw`(${SECRET_NAME})${QUOTE}(\s*[:=]\s*)${QUOTE}(?:(?:basic|bearer)\s+)?[^"'\\\s,;&})\]]+`, 'gi'), '$1$2$3$4***'],
  [/(basic|bearer)\s+[\w+/=.-]{8,}/gi, '$1 ***'],
  // 验证码和绑定码是字符串，业务错误码是数字，只处理字符串
  [/(\\?"code\\?"\s*:\s*\\?")[^"\\]+/g, '$1***'],
  [/([?&]code=)[^&\s]+/g, '$1***'],
  [new RegExp(`(^|[^0-9A-Za-z-])${CLAIM_PART}-${CLAIM_PART}-${CLAIM_PART}(?![0-9A-Za-z-])`, 'g'), '$1****-****-****'],
  [/(^|\D)(1[3-9]\d)\d{4}(\d{4})(?!\d)/g, '$1$2****$3'],
]

/** 去掉令牌、密码、验证码、绑定码，手机号只留头尾。规则由 contracts/cases/log-redaction.json 约束 */
export const redact = (text: string) => RULES.reduce((result, [pattern, replacement]) => result.replace(pattern, replacement), text)

const LEVELS: LogLevel[] = ['debug', 'info', 'warn', 'error']
let sink: LogSink | undefined
let minimum: LogLevel = 'debug'

/** 装上之前的日志直接丢弃。生产环境的 lowest 用 info，不输出调试日志 */
export function installLog(next: LogSink | undefined, lowest: LogLevel = 'debug') {
  sink = next
  minimum = lowest
}

export function describeError(error: unknown) {
  if (error instanceof Error) return `${error.name} ${error.message}`
  return typeof error === 'string' ? error : JSON.stringify(error) ?? String(error)
}

function write(level: LogLevel, tag: string, message: string, error?: unknown) {
  if (!sink || LEVELS.indexOf(level) < LEVELS.indexOf(minimum)) return
  sink(level, tag, redact(error === undefined ? message : `${message}：${describeError(error)}`))
}

/** 统一的日志入口。脱敏在这里做，换成任何 LogSink 都绕不过去 */
export const log = {
  debug: (tag: string, message: string, error?: unknown) => write('debug', tag, message, error),
  info: (tag: string, message: string, error?: unknown) => write('info', tag, message, error),
  warn: (tag: string, message: string, error?: unknown) => write('warn', tag, message, error),
  error: (tag: string, message: string, error?: unknown) => write('error', tag, message, error),
}
