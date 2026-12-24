import { onError, onUnhandledRejection } from '@dcloudio/uni-app'
import { RequestCancelled } from '@/core/api-client'
import { describeError } from '@/core/log'
import { crashReporter } from '@/core/monitoring'

function report(error: unknown, source: string) {
  if (error instanceof RequestCancelled) return
  // 平台接口失败时给的是普通对象，直接转成文字会变成 [object Object]
  crashReporter.record(typeof error === 'object' && !(error instanceof Error) ? describeError(error) : error, { source })
  // 统一日志里没有调用栈，开发时补一份
  if (import.meta.env.DEV) console.error(error)
}

/**
 * 没有处理的错误都转给 crashReporter，在 App.vue 里调用。
 * uni-app 会把 Vue 的 errorHandler 转到 onError，所以不要再设置 app.config.errorHandler，否则会漏掉或者记两次。
 */
export function reportUncaughtErrors() {
  onError(error => report(error, 'app'))
  onUnhandledRejection(({ reason }) => report(reason, 'promise'))
}
