import { beforeEach, expect, it, vi } from 'vitest'
import { ApiError } from '@/core/api-error'
import { useSession } from '@/core/session'
import { useFavorites } from '@/features/space/device-queries'
import { spaceKeys, useMoveRoom, useSetAdmin, useSpace, useSpaces } from '@/features/space/queries'
import { createTestApp, network } from './support/app'

const spaces = { mine: vi.fn(), detail: vi.fn(), favorites: vi.fn(), setAdmin: vi.fn(), moveRoom: vi.fn() }
const uni = { ...network, getStorageSync: () => '', setStorageSync: () => undefined, showToast: vi.fn(), showLoading: vi.fn(), hideLoading: vi.fn(), switchTab: vi.fn() }
vi.stubGlobal('uni', uni)

const gone = new ApiError('business', '空间不存在', 100300001)
const role = new ApiError('business', '需要空间管理员', 100300002)
const toasts = () => uni.showToast.mock.calls.map(([{ title }]) => title)
const settle = () => new Promise(resolve => setTimeout(resolve, 10))

function start() {
  const app = createTestApp({ spaces })
  app.run(() => useSession().set({ token: 't', refreshToken: 'r', tenantId: '7' }))
  return app
}

beforeEach(() => {
  vi.resetAllMocks()
  spaces.mine.mockResolvedValue([])
  spaces.detail.mockResolvedValue({ id: '11' })
  spaces.favorites.mockResolvedValue([])
})

it('空间不在了：几个页面、几个查询一起失败，只回一次首页、提示一次', async () => {
  spaces.detail.mockRejectedValue(gone)
  spaces.favorites.mockRejectedValue(gone)
  start().run(() => [useSpaces(() => true), useSpace('11'), useSpace('11'), useFavorites('11')])
  await settle()
  expect([uni.switchTab.mock.calls, toasts()]).toEqual([[[{ url: '/pages/home/index' }]], ['空间不存在']])
  expect(spaces.mine).toHaveBeenCalledTimes(2)
})

it('首页在后台时空间不在了，只刷新列表，不打断正在看的页面', async () => {
  spaces.detail.mockRejectedValue(gone)
  start().run(() => [useSpaces(() => true), useSpace('11', { background: true })])
  await settle()
  expect([uni.switchTab.mock.calls.length, toasts(), spaces.mine.mock.calls.length]).toEqual([0, [], 2])
})

it('首页和详情页看的是同一个空间时，按详情页处理', async () => {
  spaces.detail.mockRejectedValue(gone)
  start().run(() => [useSpace('11', { background: true }), useSpace('11')])
  await settle()
  expect([uni.switchTab.mock.calls.length, toasts()]).toEqual([1, ['空间不存在']])
})

it('写操作失败：身份不够时提示并刷新详情，空间不在时回首页，其他只提示', async () => {
  const setAdmin = start().run(() => [useSpace('11'), useSetAdmin()] as const)[1]
  await settle()
  for (const [error, tabs, loads] of [[role, 0, 2], [gone, 1, 2], [new ApiError('offline', '网络连接失败'), 1, 2]] as const) {
    spaces.setAdmin.mockRejectedValueOnce(error)
    await setAdmin.mutateAsync({ id: '11', userId: '2', admin: true }).catch(() => undefined)
    await settle()
    expect([toasts().slice(-1), uni.switchTab.mock.calls.length, spaces.detail.mock.calls.length]).toEqual([[error.message], tabs, loads])
  }
  expect(toasts()).toHaveLength(3)
})

it('写操作成功后刷新用到的内容，可以等刷新完才算完成', async () => {
  const { run, queryClient } = start()
  const [space, setAdmin, moveRoom] = run(() => [useSpace('11'), useSetAdmin(), useMoveRoom()] as const)
  await settle()
  await setAdmin.mutateAsync({ id: '11', userId: '2', admin: true })
  await settle()
  expect(spaces.detail).toHaveBeenCalledTimes(2)
  expect(queryClient.getQueriesData({ queryKey: spaceKeys.detail })).toHaveLength(1)

  spaces.detail.mockImplementationOnce(() => new Promise(resolve => setTimeout(() => resolve({ id: '11', spaceName: '新' }), 5)))
  await moveRoom.mutateAsync({ id: '11', roomId: '3', index: 0 })
  expect(space.data.value?.spaceName).toBe('新')
})

it('切换企业后换成新的查询，没有企业时不请求', async () => {
  const { run } = start()
  run(() => useSpaces(() => true))
  await settle()
  run(() => useSession().set({ token: 't', refreshToken: 'r', tenantId: '8' }))
  await settle()
  run(() => useSession().set({ token: 't', refreshToken: 'r' }))
  await settle()
  expect(spaces.mine).toHaveBeenCalledTimes(2)
})
