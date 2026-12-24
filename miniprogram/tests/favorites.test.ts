import { beforeEach, expect, it, vi } from 'vitest'
import { useToggleFavorite } from '@/features/space/device-queries'
import { createTestApp, network } from './support/app'

const spaces = { favorites: vi.fn(), saveFavorites: vi.fn() }
vi.stubGlobal('uni', { ...network, getStorageSync: () => '', showLoading: () => undefined, hideLoading: () => undefined, showToast: () => undefined })

const toggle = () => createTestApp({ spaces }).run(useToggleFavorite)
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
