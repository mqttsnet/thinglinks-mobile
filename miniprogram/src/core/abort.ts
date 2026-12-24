/** 用来取消请求。请求库给的 signal 和下面的实现都符合 */
export interface CancelSignal {
  readonly aborted: boolean
  addEventListener: (type: 'abort', listener: () => void) => void
  removeEventListener: (type: 'abort', listener: () => void) => void
}

type AbortListener = (event: { type: 'abort', target: AbortSignal }) => void

/** 小程序没有 DOMException，用同名的错误代替 */
function abortError() {
  const error = new Error('The operation was aborted.')
  error.name = 'AbortError'
  return error
}

/** 只实现请求库用到的部分，行为和浏览器的同名对象一致 */
export class AbortSignal {
  aborted = false
  reason: unknown = undefined
  onabort: AbortListener | null = null
  private listeners = new Map<AbortListener, boolean>()

  addEventListener(type: 'abort', listener: AbortListener, options?: { once?: boolean }) {
    if (type === 'abort' && !this.listeners.has(listener)) this.listeners.set(listener, !!options?.once)
  }

  removeEventListener(type: 'abort', listener: AbortListener) {
    if (type === 'abort') this.listeners.delete(listener)
  }

  throwIfAborted() {
    if (this.aborted) throw this.reason
  }

  /** 只给 AbortController 调用 */
  dispatchAbort(reason: unknown) {
    if (this.aborted) return
    this.aborted = true
    this.reason = reason === undefined ? abortError() : reason
    const event = { type: 'abort', target: this } as const
    this.onabort?.(event)
    // 先复制一份，执行中移除监听不影响其他监听
    for (const [listener, once] of [...this.listeners]) {
      if (once) this.listeners.delete(listener)
      listener(event)
    }
  }
}

export class AbortController {
  readonly signal = new AbortSignal()

  abort(reason?: unknown) {
    this.signal.dispatchAbort(reason)
  }
}
