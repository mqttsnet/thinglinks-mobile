import { QueryClient, VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { beforeEach, expect, it, vi } from 'vitest'
import { createApp, effectScope } from 'vue'
import { useToggleFavorite } from '@/features/space/device-queries'

const spaces = vi.hoisted(() => ({ favorites: vi.fn(), saveFavorites: vi.fn() }))
vi.mock('@/client', () => ({ thinglinks: { spaces } }))
vi.stubGlobal('uni', { getStorageSync: () => '', showLoading: () => undefined, hideLoading: () => undefined, showToast: () => undefined })

const toggle = () => createApp({}).use(createPinia()).use(VueQueryPlugin, { queryClient: new QueryClient() }).runWithContext(() => effectScope().run(useToggleFavorite)!)
const saved = (...devices: string[]) => spaces.favorites.mockResolvedValue(devices.map(deviceIdentification => ({ deviceIdentification })))

beforeEach(() => {
  vi.clearAllMocks()
  spaces.saveFavorites.mockResolvedValue(true)
})

it('按最新的列表增加和移除，不改动其他设备的顺序', async () => {
  saved('b', 'a')
  expect(await toggle().mutateAsync({ id: '11', device: 'c', add: true })).toBe(true)
  await toggle().mutateAsync({ id: '11', device: 'b', add: false })
  expect(spaces.saveFavorites.mock.calls).toEqual([['11', ['b', 'a', 'c']], ['11', ['a']]])
})

it('满 20 个时不提交', async () => {
  saved(...Array.from({ length: 20 }, (_, index) => `d${index}`))
  expect(await toggle().mutateAsync({ id: '11', device: 'new', add: true })).toBe(false)
  expect(spaces.saveFavorites).not.toHaveBeenCalled()
})
