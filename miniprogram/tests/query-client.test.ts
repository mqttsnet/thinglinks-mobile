import type { Pager } from '@/core/pager'
import type { BindableDevice } from '@/features/space/service'
import { focusManager, QueryObserver, VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, expect, it, vi } from 'vitest'
import { createSSRApp, effectScope, nextTick, ref } from 'vue'
import { ApiError } from '@/core/api-client'
import { createPager } from '@/core/pager'
import { useSession } from '@/core/session'
import { useBindableDevices } from '@/features/space/device-queries'
import { createQueryClient } from '@/query-client'

const spaces = vi.hoisted(() => ({ bindablePager: vi.fn(), bindDevice: vi.fn() }))
vi.mock('@/client', () => ({ thinglinks: { spaces } }))

let network: ((state: { isConnected: boolean }) => void) | undefined
let networkType: string
vi.stubGlobal('uni', {
  getStorageSync: () => '',
  setStorageSync: () => undefined,
  showToast: vi.fn(),
  switchTab: vi.fn(),
  onNetworkStatusChange: (listener: typeof network) => { network = listener },
  offNetworkStatusChange: () => { network = undefined },
  getNetworkType: ({ success }: { success: (result: { networkType: string }) => void }) => success({ networkType }),
})

function setup() {
  const queryClient = createQueryClient()
  const pinia = createPinia()
  setActivePinia(pinia)
  const app = createSSRApp({ render: () => null }).use(pinia).use(VueQueryPlugin, { queryClient })
  return { app, queryClient }
}

beforeEach(() => {
  vi.clearAllMocks()
  networkType = 'wifi'
})

it('没有 window 时，回到前台也会刷新过期的数据', async () => {
  expect(typeof window).toBe('undefined')
  const { queryClient } = setup()
  const queryFn = vi.fn(async () => 1)
  const stop = new QueryObserver(queryClient, { queryKey: ['a'], queryFn, staleTime: 0 }).subscribe(() => undefined)
  await vi.waitFor(() => expect(queryClient.getQueryData(['a'])).toBe(1))
  focusManager.setFocused(false)
  focusManager.setFocused(true)
  await vi.waitFor(() => expect(queryFn).toHaveBeenCalledTimes(2))
  stop()
})

it.each(['打开时有网络', '打开时就断网'])('断网恢复后自动刷新，离开的页面不刷新：%s', async (name) => {
  networkType = name === '打开时就断网' ? 'none' : 'wifi'
  const { queryClient } = setup()
  const queryFn = vi.fn(async (): Promise<number> => { throw new ApiError('offline', 'x') })
  const left = vi.fn(async () => 1)
  new QueryObserver(queryClient, { queryKey: ['left'], queryFn: left, staleTime: 0 }).subscribe(() => undefined)()
  const stop = new QueryObserver(queryClient, { queryKey: ['a'], queryFn }).subscribe(() => undefined)
  await vi.waitFor(() => expect(queryClient.getQueryState(['a'])?.status).toBe('error'))
  // 自动再试由请求层负责，这里不再试
  expect(queryFn).toHaveBeenCalledOnce()
  queryFn.mockResolvedValue(2)
  if (networkType === 'wifi') network!({ isConnected: false })
  network!({ isConnected: true })
  await vi.waitFor(() => expect(queryClient.getQueryData(['a'])).toBe(2))
  expect([queryFn.mock.calls.length, left.mock.calls.length]).toEqual([2, 1])
  stop()
})

it('离开页面时中止没有返回的查询', async () => {
  const { queryClient } = setup()
  const aborted = vi.fn()
  const stop = new QueryObserver(queryClient, {
    queryKey: ['a'],
    queryFn: ({ signal }) => new Promise(() => signal.addEventListener('abort', aborted)),
  }).subscribe(() => undefined)
  await nextTick()
  expect(aborted).not.toHaveBeenCalled()
  stop()
  expect(aborted).toHaveBeenCalledOnce()
})

it('绑定设备：换关键词重新加载，绑定后的留在原位，不漏掉往前补的，断网恢复后自动再试', async () => {
  const { app } = setup()
  useSession().set({ token: 't', refreshToken: 'r', tenantId: '7' })
  let offline = true
  const server = ['a', 'b', 'c', 'd', 'e']
  const pagers: Pager<BindableDevice>[] = []
  spaces.bindDevice.mockImplementation(async (_: string, device: string) => { server.splice(server.indexOf(device), 1) })
  spaces.bindablePager.mockImplementation((_: string, keyword: string) => {
    const pager = createPager<BindableDevice>({
      pageSize: 2,
      keyOf: device => device.deviceIdentification,
      async fetch(page) {
        if (offline) throw new ApiError('offline', 'x')
        const found = server.filter(item => item.includes(keyword))
        return { items: found.slice(page * 2 - 2, page * 2).map(deviceIdentification => ({ deviceIdentification })), hasMore: page * 2 < found.length }
      },
    })
    vi.spyOn(pager, 'stop')
    pagers.push(pager)
    return pager
  })
  const keyword = ref('')
  const scope = effectScope()
  const list = app.runWithContext(() => scope.run(() => useBindableDevices('11', keyword, () => true))!)
  const shown = () => list.devices.value?.map(({ deviceIdentification }) => deviceIdentification)
  await vi.waitFor(() => expect(list.error.value?.message).toBe('x'))
  expect(shown()).toBeUndefined()

  offline = false
  network!({ isConnected: false })
  network!({ isConnected: true })
  await vi.waitFor(() => expect(shown()).toEqual(['a', 'b']))
  list.bind('a')
  await vi.waitFor(() => expect(list.bound.has('a')).toBe(true))
  await list.loadMore()
  await list.loadMore()
  await list.loadMore()
  expect(shown()).toEqual(['a', 'b', 'c', 'd', 'e'])

  keyword.value = 'c'
  await vi.waitFor(() => expect(shown()).toEqual(['c']))
  expect(pagers[0]!.stop).toHaveBeenCalledOnce()
  scope.stop()
  expect(pagers[1]!.stop).toHaveBeenCalledOnce()
})
