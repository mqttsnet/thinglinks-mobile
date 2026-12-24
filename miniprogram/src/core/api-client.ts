import { log } from './log'

/** 统一请求头、错误分类、自动再试和令牌刷新。与 app/shared 的 ApiClient 行为一致，规则由 contracts/cases/api-client.json 和 request-retry.json 约束。 */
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

/** 用来取消请求。请求库给的 signal 和 core/abort 都符合 */
export interface CancelSignal {
  readonly aborted: boolean
  addEventListener: (type: 'abort', listener: () => void) => void
  removeEventListener: (type: 'abort', listener: () => void) => void
}

export interface HttpRequest {
  url: string
  method: 'GET' | 'POST' | 'PUT' | 'DELETE'
  headers: Record<string, string>
  body?: unknown
  signal?: CancelSignal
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
  signal?: CancelSignal
  /** 失败时能不能自动再试，默认只有 GET 可以。用 GET 发送、但会产生作用的写 false，例如发验证码；用 POST 发送的查询写 true */
  retries?: boolean
}

/** 网络不通时应当 reject，超时用 RequestTimeout。signal 取消时要真正中止请求 */
export type Transport = (request: HttpRequest) => Promise<HttpReply>

/** 传输进度。不知道总大小时 total 为 undefined */
export type TransferProgress = (done: number, total: number | undefined) => void

export interface TransferOptions {
  signal?: CancelSignal
  onProgress?: TransferProgress
}

interface FileRequest extends Omit<HttpRequest, 'method' | 'body'> { onProgress?: TransferProgress }

/** 上传和下载由平台实现。下载出错时服务端返回的是 JSON 说明，不是文件，这时返回 HttpReply */
export interface FileTransport {
  upload: (request: FileRequest & { file: string, fields?: Record<string, string> }) => Promise<HttpReply>
  download: (request: FileRequest) => Promise<HttpReply | { file: string }>
}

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

const signedOut = () => new ApiError('signed-out', '登录已失效，请重新登录')
const unavailable = () => new ApiError('unavailable', '服务暂时不可用，请稍后重试')

function throwIfCancelled(signal: CancelSignal | undefined) {
  if (signal?.aborted) throw new RequestCancelled()
}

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

  function headersOf(path: string) {
    const session = beforeSignIn(path) ? undefined : store.get()
    const headers: Record<string, string> = { Authorization: authorization }
    if (session) headers.Token = session.token
    if (session?.tenantId) headers.TenantId = session.tenantId
    return headers
  }

  /** 平台给的失败原因各不相同，在这里统一 */
  async function connect<T>(signal: CancelSignal | undefined, start: () => Promise<T>): Promise<T> {
    throwIfCancelled(signal)
    try {
      return await start()
    }
    catch (error) {
      throwIfCancelled(signal)
      throw new ApiError('offline', '网络连接失败，请稍后重试', undefined, error instanceof RequestTimeout)
    }
  }

  async function send(method: HttpRequest['method'], path: string, { query, body, signal }: RequestOptions = {}): Promise<Reply> {
    const reply = await connect(signal, () => transport({ url: baseUrl + urlOf(path, query), method, headers: headersOf(path), body, signal }))
    throwIfCancelled(signal)
    if (!isReply(reply)) throw unavailable()
    return reply
  }

  /** 查询遇到临时故障时自动再试。写操作可能已经生效，不能再发一次；等了很久才超时的也不再试 */
  async function retrying(method: HttpRequest['method'], path: string, options: RequestOptions = {}) {
    if (options.retries ?? method === 'GET') {
      for (const delay of retryDelays) {
        try {
          return await send(method, path, options)
        }
        catch (error) {
          if (!(error instanceof ApiError) || error.timeout) throw error
          await new Promise(resolve => setTimeout(resolve, delay))
        }
      }
    }
    return send(method, path, options)
  }

  function expire() {
    store.set(undefined, true)
    onExpired?.()
    return signedOut()
  }

  /** 刷新令牌只能用一次，所以同时过期的请求共用同一次刷新，也不能跟着其中一个取消 */
  function renew(used: string) {
    const latest = store.get()
    if (!latest) return Promise.reject(signedOut())
    if (latest.token !== used) return Promise.resolve()
    refreshing ??= (async () => {
      const path = '/oauth/anyTenant/refresh'
      const reply = await send('POST', path, { body: { refreshToken: latest.refreshToken } })
      // 等待时已经退出的，不能又变成已登录
      if (store.get()?.token !== latest.token) throw signedOut()
      // 服务端只用 401 表示拒绝刷新。断网、网关出错、系统繁忙都不是拒绝，保留登录态，把错误抛给调用方
      if (reply.status === 401) throw expire()
      const next = dataOf(path, reply) as Partial<Session> | null | undefined
      if (!next?.token || !next.refreshToken) throw unavailable()
      store.set({ token: next.token, refreshToken: next.refreshToken, tenantId: next.tenantId })
    })().finally(() => { refreshing = undefined })
    return refreshing
  }

  /** 令牌过期时刷新后再发一次。下载成功时得到的是文件，没有状态要判断 */
  async function authorized<File = never>(path: string, exchange: () => Promise<Reply | { file: File }>) {
    const used = store.get()?.token
    let reply = await exchange()
    if ('file' in reply) return reply
    if (used && expired(path, reply)) {
      await renew(used)
      reply = await exchange()
      if ('file' in reply) return reply
      // 刚换的令牌也不被接受，再试没有意义
      if (expired(path, reply)) throw expire()
    }
    // 只要求登录的接口（/anyone/）与资源无关，重新获取也没有用
    if (forbidden(path, reply) && !path.includes('/anyone/')) onForbidden?.()
    return reply
  }

  /** 失败时记一条。参数和返回内容可能有个人信息，不记 */
  async function logged<T>(method: HttpRequest['method'], path: string, run: () => Promise<T>) {
    try {
      return await run()
    }
    catch (error) {
      if (error instanceof ApiError) log.warn('network', [method, path, error.kind, error.code].filter(item => item !== undefined).join(' '))
      throw error
    }
  }

  function platformFiles() {
    if (!files) throw new Error('没有提供上传和下载的实现')
    return files
  }

  const request = <T>(method: HttpRequest['method'], path: string, options?: RequestOptions) => logged(method, path, async () => {
    const reply = await authorized(path, () => retrying(method, path, options))
    return dataOf(path, reply as Reply) as T
  })

  return Object.assign(request, {
    /** 上传不自动再试，避免重复保存。file 是本机文件的路径 */
    upload: <T>(path: string, file: string, { fields, signal, onProgress }: TransferOptions & { fields?: Record<string, string> } = {}) => logged('POST', path, async () => {
      const reply = await authorized(path, async () => {
        const result = await connect(signal, () => platformFiles().upload({ url: baseUrl + path, headers: headersOf(path), file, fields, signal, onProgress }))
        if (!isReply(result)) throw unavailable()
        return result
      })
      return dataOf(path, reply as Reply) as T
    }),

    /** 返回临时文件的路径，只在这次启动期间有效，要长期保留用 uni.saveFile。没有下载完不会得到文件 */
    download: (path: string, { query, signal, onProgress }: TransferOptions & Pick<RequestOptions, 'query'> = {}) => logged('GET', path, async () => {
      const reply = await authorized<string>(path, async () => {
        const result = await connect(signal, () => platformFiles().download({ url: baseUrl + urlOf(path, query), headers: headersOf(path), signal, onProgress }))
        if ('file' in result) return result
        if (!isReply(result)) throw unavailable()
        return result
      })
      if ('file' in reply) return reply.file
      dataOf(path, reply)
      throw unavailable()
    }),
  })
}
