import type { CancelSignal } from './abort'
import type { HttpReply, Reply } from './api-error'
import type { DownloadedFile, FileTransport } from './api-files'
import { ApiError, dataOf, isBeforeSignIn, isExpired, isForbidden, isReply, RequestTimeout, signedOut, throwIfCancelled, unavailable } from './api-error'
import { createFileClient } from './api-files'
import { language, t } from './i18n'
import { log } from './log'

export interface Session {
  token: string
  refreshToken: string
  /** 刚注册、还没加入企业的用户没有 */
  tenantId?: string
}

export interface SessionStore {
  get: () => Session | undefined
  /** expired：因为登录失效被退出，不是用户自己退出 */
  set: (session: Session | undefined, expired?: boolean) => void
}

/** 地址和请求头已经填好的请求 */
export interface OutgoingRequest {
  url: string
  headers: Record<string, string>
  signal?: CancelSignal
}

export interface HttpRequest extends OutgoingRequest {
  method: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
}

export interface RequestOptions {
  /** 值为 undefined 的参数不发送 */
  query?: Record<string, string | undefined>
  body?: unknown
  signal?: CancelSignal
  /** 失败时能不能自动再试，默认只有 GET 可以。用 GET 发送、但会产生作用的写 false，例如发验证码；用 POST 发送的查询写 true */
  retries?: boolean
}

/** 网络不通时应当 reject，超时用 RequestTimeout。signal 取消时要真正中止请求 */
export type Transport = (request: HttpRequest) => Promise<HttpReply>

/** 发送一次并读取结果。start 调用平台的接口 */
export type Send = <Sent extends HttpReply | DownloadedFile, Result>(
  method: HttpRequest['method'],
  path: string,
  options: RequestOptions,
  start: (request: OutgoingRequest) => Promise<Sent>,
  read: (reply: Reply | DownloadedFile) => Result,
) => Promise<Result>

function urlOf(path: string, query: RequestOptions['query'] = {}) {
  const pairs = Object.entries(query).flatMap(([name, value]) => value === undefined ? [] : [`${name}=${encodeURIComponent(value)}`])
  return pairs.length ? `${path}?${pairs.join('&')}` : path
}

export type ApiClient = ReturnType<typeof createApiClient>

/** 统一请求头、错误分类、自动再试和令牌刷新。与 app/shared 的 ApiClient 行为一致，规则由 contracts/cases/api-client.json 和 request-retry.json 约束 */
export function createApiClient({ transport, files, store, baseUrl, authorization, retryDelays = [], onForbidden, onExpired }: {
  transport: Transport
  files?: FileTransport
  store: SessionStore
  baseUrl: string
  authorization: string
  /** 查询失败后隔多久再试，单位毫秒。有几个就再试几次 */
  retryDelays?: readonly number[]
  /** 网关返回没有资源权限时调用，用来重新获取权限 */
  onForbidden?: () => void
  /** 登录失效被退出时调用，用户自己退出不调用 */
  onExpired?: () => void
}) {
  let refreshing: Promise<void> | undefined

  /** 服务端按 Locale 翻译错误提示 */
  function headersOf(path: string) {
    const session = isBeforeSignIn(path) ? undefined : store.get()
    const headers: Record<string, string> = { Locale: language.value, Authorization: authorization }
    if (session) headers.Token = session.token
    if (session?.tenantId) headers.TenantId = session.tenantId
    return headers
  }

  /** 发一次。平台给的失败原因各不相同，在这里统一 */
  async function exchange(path: string, { query, signal }: RequestOptions, start: (request: OutgoingRequest) => Promise<HttpReply | DownloadedFile>) {
    throwIfCancelled(signal)
    let reply: HttpReply | DownloadedFile
    try {
      reply = await start({ url: baseUrl + urlOf(path, query), headers: headersOf(path), signal })
    }
    catch (error) {
      throwIfCancelled(signal)
      throw new ApiError('offline', t('error.offline'), undefined, error instanceof RequestTimeout)
    }
    throwIfCancelled(signal)
    if ('file' in reply || isReply(reply)) return reply
    throw unavailable()
  }

  /** 查询遇到临时故障时自动再试。写操作可能已经生效，不能再发一次；等了很久才超时的也不再试 */
  async function retrying<T>(run: () => Promise<T>) {
    for (const delay of retryDelays) {
      try {
        return await run()
      }
      catch (error) {
        if (!(error instanceof ApiError) || error.timeout) throw error
        await new Promise(resolve => setTimeout(resolve, delay))
      }
    }
    return run()
  }

  function expire() {
    store.set(undefined, true)
    onExpired?.()
    return signedOut()
  }

  async function refresh(latest: Session) {
    const path = '/oauth/anyTenant/refresh'
    const reply = await exchange(path, {}, request => transport({ ...request, method: 'POST', body: { refreshToken: latest.refreshToken } })) as Reply
    // 等待时已经退出的，不能又变成已登录
    if (store.get()?.token !== latest.token) throw signedOut()
    // 服务端只用 401 表示拒绝刷新。断网、网关出错、系统繁忙都不是拒绝，保留登录态，把错误抛给调用方
    if (reply.status === 401) throw expire()
    const next = dataOf(path, reply) as Partial<Session> | null | undefined
    if (!next?.token || !next.refreshToken) throw unavailable()
    store.set({ token: next.token, refreshToken: next.refreshToken, tenantId: next.tenantId })
  }

  /** 刷新令牌只能用一次，所以同时过期的请求共用同一次刷新，也不能跟着其中一个取消 */
  async function renew(used: string) {
    const latest = store.get()
    if (!latest) throw signedOut()
    if (latest.token !== used) return
    refreshing ??= refresh(latest).finally(() => { refreshing = undefined })
    return refreshing
  }

  /** 令牌过期时刷新后再发一次。下载成功时得到的是文件，没有状态要判断 */
  async function authorized(path: string, run: () => Promise<Reply | DownloadedFile>) {
    const used = store.get()?.token
    let reply = await run()
    if (used && !('file' in reply) && isExpired(path, reply)) {
      await renew(used)
      reply = await run()
      // 刚换的令牌也不被接受，再试没有意义
      if (!('file' in reply) && isExpired(path, reply)) throw expire()
    }
    // 只要求登录的接口（/anyone/）与资源无关，重新获取也没有用
    if (!('file' in reply) && isForbidden(path, reply) && !path.includes('/anyone/')) onForbidden?.()
    return reply
  }

  const send: Send = async (method, path, options, start, read) => {
    const run = () => exchange(path, options, start)
    try {
      return read(await authorized(path, () => options.retries ? retrying(run) : run()))
    }
    catch (error) {
      // 参数和返回内容可能有个人信息，不记
      if (error instanceof ApiError) log.warn('network', [method, path, error.kind, error.code].filter(item => item !== undefined).join(' '))
      throw error
    }
  }

  const request = <T>(method: HttpRequest['method'], path: string, options: RequestOptions = {}) =>
    send(method, path, { ...options, retries: options.retries ?? method === 'GET' }, outgoing => transport({ ...outgoing, method, body: options.body }), reply => dataOf(path, reply as Reply) as T)

  return Object.assign(request, createFileClient(files, send))
}
