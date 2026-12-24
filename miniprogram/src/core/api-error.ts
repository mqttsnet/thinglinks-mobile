import type { CancelSignal } from './abort'
import { t } from './i18n'

/** offline：连不上网络；unavailable：连上了，但返回的不是约定的内容，例如网关的错误页面 */
export type ApiErrorKind = 'offline' | 'unavailable' | 'signed-out' | 'forbidden' | 'business'

export class ApiError extends Error {
  constructor(readonly kind: ApiErrorKind, message: string, readonly code?: number, readonly timeout = false) {
    super(message)
  }
}

/** 等了很久没有答复 */
export class RequestTimeout extends Error {}

/** 离开页面或者用户取消。不是错误，不记日志，也不提示 */
export class RequestCancelled extends Error {
  constructor() {
    super('请求已取消')
  }
}

export const signedOut = () => new ApiError('signed-out', t('auth.expired'))
export const unavailable = () => new ApiError('unavailable', t('error.unavailable'))

export function throwIfCancelled(signal: CancelSignal | undefined) {
  if (signal?.aborted) throw new RequestCancelled()
}

export interface HttpReply {
  status: number
  /** 网关出错时可能是网页或空内容 */
  body: unknown
}

/** 符合约定的答复 */
export interface Reply {
  status: number
  body: { code: number, data?: unknown, msg?: string | null }
}

/** 登录前的接口不带登录态，返回的错误都是业务错误，不代表登录失效 */
export const isBeforeSignIn = (path: string) => path.includes('/anyTenant/')

export const isReply = (reply: object): reply is Reply => typeof ((reply as HttpReply).body as Reply['body'] | null | undefined)?.code === 'number'
export const isExpired = (path: string, { status }: Reply) => status === 401 && !isBeforeSignIn(path)
export const isForbidden = (path: string, { status }: Reply) => status === 403 && !isBeforeSignIn(path)

/** 取出内容，不成功的转成 ApiError */
export function dataOf(path: string, reply: Reply) {
  const { code, data, msg } = reply.body
  if (isExpired(path, reply)) throw signedOut()
  if (isForbidden(path, reply)) throw new ApiError('forbidden', msg ?? t('error.forbidden'), code)
  if (code !== 0) throw new ApiError('business', msg ?? t('error.failed'), code)
  return data
}
