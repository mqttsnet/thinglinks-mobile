import { log } from './log'

/** 统一请求头、错误分类和令牌刷新。与 app/shared 的 ApiClient 行为一致，规则由 contracts/cases/api-client.json 约束。 */
export interface Session {
  token: string
  refreshToken: string
  /** 刚注册、还没加入企业的用户没有 */
  tenantId?: string
}

export interface SessionStore {
  get: () => Session | undefined
  set: (session: Session | undefined) => void
}

export interface HttpRequest {
  url: string
  method: 'GET' | 'POST' | 'PUT' | 'DELETE'
  headers: Record<string, string>
  body?: unknown
}

export interface HttpReply {
  status: number
  /** 网关出错时可能是网页或空内容 */
  body: unknown
}

interface Reply {
  status: number
  body: { code: number, data?: unknown, msg?: string | null }
}

export interface RequestOptions {
  /** 值为 undefined 的参数不发送 */
  query?: Record<string, string | undefined>
  body?: unknown
}

/** 网络不通时应当 reject */
export type Transport = (request: HttpRequest) => Promise<HttpReply>

/** offline：连不上网络；unavailable：连上了，但返回的不是约定的内容，例如网关的错误页面 */
export type ApiErrorKind = 'offline' | 'unavailable' | 'signed-out' | 'forbidden' | 'business'

export class ApiError extends Error {
  constructor(readonly kind: ApiErrorKind, message: string, readonly code?: number) {
    super(message)
  }
}

const signedOut = () => new ApiError('signed-out', '登录已失效，请重新登录')
const unavailable = () => new ApiError('unavailable', '服务暂时不可用，请稍后重试')

/** 登录前的接口不带登录态，返回的错误都是业务错误，不代表登录失效 */
const beforeSignIn = (path: string) => path.includes('/anyTenant/')

const isReply = (reply: HttpReply): reply is Reply => typeof (reply.body as Reply['body'] | null | undefined)?.code === 'number'

const expired = (path: string, reply: Reply) => reply.status === 401 && !beforeSignIn(path)
const forbidden = (path: string, reply: Reply) => reply.status === 403 && !beforeSignIn(path)

function dataOf(path: string, reply: Reply) {
  if (expired(path, reply)) throw signedOut()
  if (forbidden(path, reply)) throw new ApiError('forbidden', reply.body.msg ?? '没有权限', reply.body.code)
  if (reply.body.code !== 0) throw new ApiError('business', reply.body.msg ?? '操作失败', reply.body.code)
  return reply.body.data
}

function urlOf(path: string, query: RequestOptions['query'] = {}) {
  const pairs = Object.entries(query).flatMap(([name, value]) => value === undefined ? [] : [`${name}=${encodeURIComponent(value)}`])
  return pairs.length ? `${path}?${pairs.join('&')}` : path
}

export type ApiClient = ReturnType<typeof createApiClient>

export function createApiClient({ transport, store, baseUrl, authorization, onForbidden, onExpired }: {
  transport: Transport
  store: SessionStore
  baseUrl: string
  authorization: string
  /** 网关返回没有资源权限时调用，用来重新获取权限 */
  onForbidden?: () => void
  /** 登录失效被退出时调用，用户自己退出不调用 */
  onExpired?: () => void
}) {
  let refreshing: Promise<void> | undefined

  async function send(method: HttpRequest['method'], path: string, { query, body }: RequestOptions = {}): Promise<Reply> {
    const session = beforeSignIn(path) ? undefined : store.get()
    const headers: Record<string, string> = { Authorization: authorization }
    if (session) headers.Token = session.token
    if (session?.tenantId) headers.TenantId = session.tenantId
    const reply = await transport({ url: baseUrl + urlOf(path, query), method, headers, body })
      .catch(() => { throw new ApiError('offline', '网络连接失败，请稍后重试') })
    if (!isReply(reply)) throw unavailable()
    return reply
  }

  function expire() {
    store.set(undefined)
    onExpired?.()
    return signedOut()
  }

  /** 刷新令牌只能用一次，所以同时过期的请求共用同一次刷新 */
  function renew(used: string) {
    const latest = store.get()
    if (!latest) return Promise.reject(signedOut())
    if (latest.token !== used) return Promise.resolve()
    refreshing ??= (async () => {
      const path = '/oauth/anyTenant/refresh'
      const reply = await send('POST', path, { body: { refreshToken: latest.refreshToken } })
      // 服务端只用 401 表示拒绝刷新。断网、网关出错、系统繁忙都不是拒绝，保留登录态，把错误抛给调用方
      if (reply.status === 401) throw expire()
      const next = dataOf(path, reply) as Partial<Session> | null | undefined
      if (!next?.token || !next.refreshToken) throw unavailable()
      store.set({ token: next.token, refreshToken: next.refreshToken, tenantId: next.tenantId })
    })().finally(() => { refreshing = undefined })
    return refreshing
  }

  async function exchange(method: HttpRequest['method'], path: string, options?: RequestOptions): Promise<unknown> {
    const used = store.get()?.token
    let reply = await send(method, path, options)
    if (used && expired(path, reply)) {
      await renew(used)
      reply = await send(method, path, options)
      // 刚换的令牌也不被接受，再试没有意义
      if (expired(path, reply)) throw expire()
    }
    // 只要求登录的接口（/anyone/）与资源无关，重新获取也没有用
    if (forbidden(path, reply) && !path.includes('/anyone/')) onForbidden?.()
    return dataOf(path, reply)
  }

  return async function request<T>(method: HttpRequest['method'], path: string, options?: RequestOptions): Promise<T> {
    try {
      return await exchange(method, path, options) as T
    }
    catch (error) {
      // 参数和返回内容可能有个人信息，不记
      if (error instanceof ApiError) log.warn('network', [method, path, error.kind, error.code].filter(item => item !== undefined).join(' '))
      throw error
    }
  }
}
