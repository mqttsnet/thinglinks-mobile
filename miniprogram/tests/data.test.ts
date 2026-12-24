import type { HttpRequest, Session } from '@/core/api-client'
import type { HttpReply } from '@/core/api-error'
import type { RealtimeTransport } from '@/core/realtime'
import type { Update } from '@/features/version/version-checker'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { ref } from 'vue'
import { AbortController } from '@/core/abort'
import { createApiClient } from '@/core/api-client'
import { ApiError, RequestCancelled, RequestTimeout } from '@/core/api-error'
import { createLocalCache } from '@/core/local-cache'
import { installLog } from '@/core/log'
import { createPager } from '@/core/pager'
import { createRealtimeChannel, reconnectDelay } from '@/core/realtime'
import { createVersionChecker } from '@/features/version/version-checker'
import { createVersionWatch } from '@/features/version/version-watch'
import { cacheStore } from '@/platform/cache-store'
import pagings from '../../contracts/cases/paging.json'
import delays from '../../contracts/cases/reconnect-delay.json'
import retries from '../../contracts/cases/request-retry.json'
import versions from '../../contracts/cases/version-check.json'

const logs: string[] = []
beforeEach(() => {
  logs.length = 0
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`))
})
afterEach(() => {
  installLog(undefined)
  vi.useRealTimers()
})

const ok = (data: unknown): HttpReply => ({ status: 200, body: { code: 0, data } })
const signedIn = (tenantId?: string): Session => ({ token: 't', refreshToken: 'r', tenantId })

function client(transport: (request: HttpRequest) => Promise<HttpReply>, retryDelays: number[] = [], session: Session | undefined = signedIn('7')) {
  const state = { session: session as Session | undefined }
  const request = createApiClient({ baseUrl: '', authorization: 'x', retryDelays, transport, store: { get: () => state.session, set: (next) => { state.session = next } } })
  return { request, state }
}

it.each(retries)('自动再试：$name', async ({ method, retries: canRetry, replies, attempts, error }) => {
  let sent = 0
  const { request } = client(async () => {
    switch (replies[sent++]) {
      case 'offline': throw new Error('offline')
      case 'timeout': throw new RequestTimeout()
      case 'unavailable': return { status: 502, body: '<html>' }
      case 'business': return { status: 200, body: { code: -9, msg: 'no' } }
      default: return ok(true)
    }
  }, [0, 0])
  const result = await request(method as HttpRequest['method'], '/a', { retries: canRetry }).then(() => null, (reason: ApiError) => reason.kind)
  expect([result, sent]).toEqual([error, attempts])
})

it('取消后不再试，不算错误，不记日志', async () => {
  const controller = new AbortController()
  const transport = vi.fn(async () => {
    controller.abort()
    throw new Error('request:fail abort')
  })
  await expect(client(transport, [0, 0]).request('GET', '/a', { signal: controller.signal })).rejects.toBeInstanceOf(RequestCancelled)
  await expect(client(transport).request('GET', '/a', { signal: controller.signal })).rejects.toBeInstanceOf(RequestCancelled)
  expect([transport.mock.calls.length, logs]).toEqual([1, []])
})

it('取消其中一个请求时，不影响大家共用的令牌刷新', async () => {
  const controller = new AbortController()
  const { request, state } = client(async ({ url, headers, signal }) => {
    if (url.endsWith('/refresh')) {
      expect(signal).toBeUndefined()
      controller.abort()
      return ok({ token: 'new', refreshToken: 'r2', tenantId: '7' })
    }
    return headers.Token === 'new' ? ok(url) : { status: 401, body: { code: 40001 } }
  })
  const results = await Promise.allSettled([request('GET', '/a', { signal: controller.signal }), request('GET', '/b')])
  expect(results).toMatchObject([{ status: 'rejected', reason: expect.any(RequestCancelled) }, { status: 'fulfilled', value: '/b' }])
  expect(state.session?.token).toBe('new')
})

it.each(pagings)('分页：$name', async ({ pageSize, server: initial, actions, items, requested, hasMore }) => {
  const server = [...initial] as string[]
  const actual: number[] = []
  const pager = createPager<string>({
    pageSize,
    keyOf: item => item,
    async fetch(page) {
      actual.push(page)
      const from = (page - 1) * pageSize
      return { items: server.slice(from, from + pageSize), hasMore: from + pageSize < server.length }
    },
  })
  for (const [action, item] of actions as string[][]) {
    if (action === 'refresh') await pager.refresh()
    else if (action === 'more') await pager.loadMore()
    else if (action === 'insert') server.unshift(item!)
    else {
      server.splice(server.indexOf(item!), 1)
      pager.markGone(item!)
    }
  }
  expect([pager.state.value.items, actual, pager.state.value.hasMore]).toEqual([items, requested, hasMore])
})

it('分页：刷新和离开页面时中止之前的请求，失败后可以再试', async () => {
  const signals: { aborted: boolean }[] = []
  const answers: ((value: { items: string[], hasMore: boolean } | Error) => void)[] = []
  const pager = createPager<string>({
    pageSize: 1,
    keyOf: item => item,
    fetch: (_, signal) => new Promise((resolve, reject) => {
      signals.push(signal)
      answers.push(value => value instanceof Error ? reject(value) : resolve(value))
    }),
  })
  const first = pager.refresh()
  const second = pager.refresh()
  expect(signals.map(({ aborted }) => aborted)).toEqual([true, false])
  answers[0]!({ items: ['old'], hasMore: false })
  answers[1]!(new ApiError('offline', 'x'))
  await Promise.all([first, second])
  expect(pager.state.value).toEqual({ hasMore: false, refreshing: false, loadingMore: false, error: expect.objectContaining({ kind: 'offline' }), moreError: undefined })

  const third = pager.refresh()
  expect(pager.state.value.error).toBeUndefined()
  answers[2]!({ items: ['a'], hasMore: true })
  await third
  const more = pager.loadMore()
  answers[3]!(new ApiError('unavailable', 'x'))
  await more
  expect(pager.state.value).toMatchObject({ items: ['a'], hasMore: true, loadingMore: false, moreError: { kind: 'unavailable' } })

  const last = pager.loadMore()
  pager.stop()
  answers[4]!(new RequestCancelled())
  await last
  expect(signals[4]!.aborted).toBe(true)
  expect(pager.state.value.items).toEqual(['a'])
})

it('分页：等待第一页时才绑定的，也不会漏掉后面的', async () => {
  let answer: ((value: { items: string[], hasMore: boolean }) => void) | undefined
  const requested: number[] = []
  const pager = createPager<string>({ pageSize: 2, keyOf: item => item, fetch: (page) => {
    requested.push(page)
    return new Promise((resolve) => { answer = resolve })
  } })
  const loading = pager.refresh()
  pager.markGone('a')
  answer!({ items: ['a', 'b'], hasMore: true })
  await loading
  const more = pager.loadMore()
  answer!({ items: ['b', 'c'], hasMore: false })
  await more
  expect([requested, pager.state.value.items]).toEqual([[1, 1], ['a', 'b', 'c']])
})

const storage = new Map<string, unknown>()
const uni = {
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  getStorageInfoSync: () => ({ keys: [...storage.keys()] }),
}
vi.stubGlobal('uni', uni)
const isText = (value: unknown): value is string => typeof value === 'string'

it('缓存按企业分开，退出时只清自己的，不动登录态、同意记录和首页空间', async () => {
  storage.clear()
  for (const key of ['thinglinks.session', 'thinglinks.privacyConsent', 'homeSpace.7']) storage.set(key, 'keep')
  const cache = createLocalCache(cacheStore, signedIn('7'))
  cache.write('name', 'a')
  expect(cache.read('name', isText)).toBe('a')
  cache.onSession(signedIn('8'))
  expect(cache.read('name', isText)).toBeUndefined()
  expect(await cache.refresh('name', async () => 'b')).toBe('b')
  // 等待时换了企业，不能存到新企业名下
  await cache.refresh('late', async () => {
    cache.onSession(signedIn('9'))
    return 'c'
  })
  expect(cache.read('late', isText)).toBeUndefined()
  cache.onSession(signedIn('7'))
  expect(cache.read('name', isText)).toBe('a')

  cache.onSession(undefined)
  cache.write('name', 'x')
  expect([...storage.keys()]).toEqual(['thinglinks.session', 'thinglinks.privacyConsent', 'homeSpace.7'])
})

it('缓存看不懂、太大、写不进去时当作没有', () => {
  storage.clear()
  const cache = createLocalCache(cacheStore, signedIn('7'))
  storage.set('thinglinks.cache/7/a', '{')
  cache.write('b', 1)
  expect([cache.read('a', isText), cache.read('b', isText), storage.size]).toEqual([undefined, undefined, 0])

  cache.write('c', 'old')
  cache.write('c', 'x'.repeat(200 * 1024))
  expect(cache.read('c', isText)).toBeUndefined()

  vi.stubGlobal('uni', { ...uni, setStorageSync: () => { throw new Error('exceed storage max size') } })
  cache.write('d', 'x')
  expect(cache.read('d', isText)).toBeUndefined()
  vi.stubGlobal('uni', uni)
})

const skippedStore = (version?: string) => ({ load: () => version, save: (next: string) => { version = next } })

it.each(versions)('版本检查：$name', async ({ current, latest, minimum, skipped, advice }) => {
  const update = await createVersionChecker({ current, source: async () => ({ latest, minimum }), skipped: skippedStore(skipped ?? undefined) }).check()
  expect(update?.advice ?? 'none').toBe(advice)
})

it('没有配置、查询失败或者超时都不影响启动；必须更新的不能跳过', async () => {
  const check = (source?: () => Promise<never>) => createVersionChecker({ current: '1.0.0', source, skipped: skippedStore() }).check()
  expect(await check()).toBeUndefined()
  expect(await check(async () => { throw new Error('bad') })).toBeUndefined()
  vi.useFakeTimers()
  const waiting = check(() => new Promise(() => undefined))
  await vi.advanceTimersByTimeAsync(5_000)
  expect(await waiting).toBeUndefined()
  vi.useRealTimers()

  const policy = { latest: '1.1.0', minimum: null as string | null }
  const checker = createVersionChecker({ current: '1.0.0', source: async () => policy, skipped: skippedStore() })
  checker.skip((await checker.check())!)
  expect(await checker.check()).toBeUndefined()
  policy.minimum = '1.1.0'
  checker.skip((await checker.check())!)
  expect(await checker.check()).toMatchObject({ advice: 'required' })
})

it('启动时检查一次，回到前台超过 6 小时再查；必须更新的每次回来都显示', async () => {
  const HOUR = 60 * 60_000
  let update: Update | undefined
  const check = vi.fn(async () => update)
  const open = vi.fn()
  const watch = createVersionWatch({ check, skip: vi.fn() }, open)
  await watch.onForeground(0)
  await watch.onForeground(5 * HOUR)
  expect([check.mock.calls.length, open.mock.calls.length]).toEqual([1, 0])
  update = { advice: 'optional', policy: { latest: '1.1.0' } }
  await watch.onForeground(6 * HOUR)
  watch.later()
  await watch.onForeground(7 * HOUR)
  expect([check.mock.calls.length, open.mock.calls.length]).toEqual([2, 1])
  update = { advice: 'required', policy: { latest: '2.0.0' } }
  await watch.onForeground(13 * HOUR)
  await watch.onForeground(13 * HOUR)
  expect([check.mock.calls.length, open.mock.calls.length]).toEqual([3, 3])
})

it.each(delays)('第 $failures 次断开后等 $seconds 秒重连', ({ failures, seconds }) => expect(reconnectDelay(failures)).toBe(seconds))

it('没有配置实时通道时不连接', () => {
  const channel = createRealtimeChannel(() => signedIn('7'))
  const stop = channel.run()
  channel.subscribe('a', () => undefined)()
  stop()
  expect(channel.state.value).toBe('unsupported')
})

it('实时通道：断线重连并恢复订阅，换企业重新连接，退到后台断开', async () => {
  vi.useFakeTimers()
  const session = ref<Session | undefined>(signedIn('7'))
  const events: string[] = []
  let connection: Parameters<RealtimeTransport['connect']>[1] | undefined
  let fails = false
  const channel = createRealtimeChannel(() => session.value, {
    async connect({ tenantId }, handlers) {
      events.push(`connect ${tenantId}`)
      if (fails) throw new Error('offline')
      connection = handlers
      return { subscribe: topic => void events.push(`+${topic}`), unsubscribe: topic => void events.push(`-${topic}`), close: () => void events.push('close') }
    },
  })
  const take = () => events.splice(0)
  const received: string[] = []
  const stop = channel.run()
  await vi.advanceTimersByTimeAsync(0)
  const unsubscribe = channel.subscribe('a', content => received.push(content))
  const other = channel.subscribe('a', () => { throw new Error('页面出错') })
  connection!.onMessage({ topic: 'a', content: '1' })
  connection!.onMessage({ topic: 'b', content: '2' })
  expect([take(), received, channel.state.value]).toEqual([['connect 7', '+a'], ['1'], 'connected'])

  // 刷新令牌不重连
  session.value = { ...signedIn('7'), token: 'new' }
  fails = true
  connection!.onClose()
  expect(channel.state.value).toBe('waiting')
  await vi.advanceTimersByTimeAsync(1_000 + 2_000)
  fails = false
  await vi.advanceTimersByTimeAsync(5_000)
  expect([take(), channel.state.value]).toEqual([['connect 7', 'connect 7', 'connect 7', '+a'], 'connected'])

  session.value = signedIn('8')
  await vi.advanceTimersByTimeAsync(0)
  expect(take()).toEqual(['close', 'connect 8', '+a'])
  unsubscribe()
  other()
  session.value = undefined
  expect([take(), channel.state.value]).toEqual([['-a', 'close'], 'idle'])

  session.value = signedIn('8')
  await vi.advanceTimersByTimeAsync(0)
  stop()
  await vi.advanceTimersByTimeAsync(60_000)
  expect([take(), channel.state.value]).toEqual([['connect 8', 'close'], 'idle'])
})
