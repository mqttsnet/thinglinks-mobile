import { InfiniteQueryObserver, QueryClient } from '@tanstack/vue-query'
import { afterAll, beforeAll, expect, it, vi } from 'vitest'
import { AbortController } from '@/core/abort'

// 小程序没有这两个全局对象。打包和测试用的是同一个插件，见 scripts/abort-controller.ts
beforeAll(() => {
  vi.stubGlobal('AbortController', undefined)
  vi.stubGlobal('AbortSignal', undefined)
})
afterAll(() => vi.unstubAllGlobals())

it('没有全局 AbortController 时可以查询', async () => {
  expect(typeof globalThis.AbortController).toBe('undefined')
  const client = new QueryClient()
  await expect(client.fetchQuery({ queryKey: ['a'], queryFn: ({ signal }) => ({ aborted: signal.aborted }) })).resolves.toEqual({ aborted: false })
})

it('取消查询时通知 signal', async () => {
  const client = new QueryClient()
  const aborted = vi.fn()
  const pending = client.fetchQuery({
    queryKey: ['b'],
    queryFn: ({ signal }) => new Promise((_, reject) => signal.addEventListener('abort', () => {
      aborted(signal.aborted)
      reject(signal.reason)
    })),
  }).catch((error: unknown) => error)
  await client.cancelQueries({ queryKey: ['b'] })
  expect(await pending).toBeInstanceOf(Error)
  expect(aborted.mock.calls).toEqual([[true]])
})

it('无限查询可以翻页，翻页时也能取消', async () => {
  const client = new QueryClient()
  let blocked = false
  const observer = new InfiniteQueryObserver(client, {
    queryKey: ['c'],
    initialPageParam: 1,
    queryFn: ({ pageParam, signal }) => blocked
      ? new Promise<number>((_, reject) => signal.addEventListener('abort', () => reject(signal.reason)))
      : pageParam,
    getNextPageParam: last => last + 1,
  })
  const stop = observer.subscribe(() => undefined)
  await vi.waitFor(() => expect(observer.getCurrentResult().data?.pages).toEqual([1]))
  await observer.fetchNextPage()
  expect(observer.getCurrentResult().data?.pages).toEqual([1, 2])
  blocked = true
  const next = observer.fetchNextPage()
  await client.cancelQueries({ queryKey: ['c'] })
  await next
  expect(observer.getCurrentResult()).toMatchObject({ isFetching: false, data: { pages: [1, 2] } })
  stop()
})

it('最小实现和浏览器的行为一致', () => {
  const controller = new AbortController()
  const { signal } = controller
  const calls: string[] = []
  const removed = () => calls.push('removed')
  const listener = () => calls.push('listener')
  signal.onabort = () => calls.push('onabort')
  signal.addEventListener('abort', listener)
  signal.addEventListener('abort', listener)
  signal.addEventListener('abort', () => calls.push('once'), { once: true })
  signal.addEventListener('abort', removed)
  signal.removeEventListener('abort', removed)
  signal.throwIfAborted()
  expect([signal.aborted, signal.reason]).toEqual([false, undefined])

  controller.abort('first')
  controller.abort('second')
  expect([signal.aborted, signal.reason, calls]).toEqual([true, 'first', ['onabort', 'listener', 'once']])
  expect(() => signal.throwIfAborted()).toThrow('first')

  const byDefault = new AbortController()
  byDefault.abort()
  expect(byDefault.signal.reason).toMatchObject({ name: 'AbortError' })
})
