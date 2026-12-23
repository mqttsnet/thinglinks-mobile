import type { Session } from '@/core/api-client'
import type { TenantEntry } from '@/features/tenant/service'
import { QueryClient } from '@tanstack/vue-query'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, expect, it, vi } from 'vitest'
import { ApiError } from '@/core/api-client'
import { useSession } from '@/core/session'
import { useHomeSpace } from '@/features/space/home-space'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { usePendingInvitation } from '@/features/space/pending-invitation'
import { watchSessionChange } from '@/session-change'

const tenants = vi.hoisted(() => ({ entryTo: vi.fn(), enter: vi.fn(), join: vi.fn() }))
vi.mock('@/client', () => ({ thinglinks: { tenants } }))

const storage = new Map<string, unknown>()
const answers = { modal: true }
const uni = {
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  navigateTo: vi.fn(),
  switchTab: vi.fn(({ success }: { success?: () => void }) => success?.()),
  showToast: vi.fn(),
  showLoading: vi.fn(),
  hideLoading: vi.fn(),
  showModal: vi.fn(async (_: { content: string }) => ({ confirm: answers.modal, cancel: !answers.modal })),
  scanCode: vi.fn(),
  openSetting: vi.fn(),
}
vi.stubGlobal('uni', uni)

const PREVIEW = { url: '/pages-space/preview/index' }
const qr = (tenantId: string) => JSON.stringify({ scene: 'spaceInvitation', tenantId, token: 'secret' })
const sessionOf = (tenantId?: string): Session => ({ token: `t-${tenantId}`, refreshToken: 'r', tenantId })
const scanned = (...results: (string | { errMsg: string })[]) => results.forEach(result => uni.scanCode.mockImplementationOnce(({ success, fail }) => typeof result === 'string' ? success({ result }) : fail(result)))

let queryClient: QueryClient

function start(tenantId: string | undefined, entry?: Omit<TenantEntry, 'id'>) {
  if (entry) tenants.entryTo.mockImplementation(async (id: string) => ({ id, ...entry }))
  useSession().set(sessionOf(tenantId))
  queryClient = new QueryClient()
  watchSessionChange(createdPinia, queryClient)
  return { ...useInvitationEntry(), pending: usePendingInvitation() }
}

let createdPinia: ReturnType<typeof createPinia>
beforeEach(() => {
  vi.clearAllMocks()
  uni.scanCode.mockReset()
  storage.clear()
  answers.modal = true
  createdPinia = createPinia()
  setActivePinia(createdPinia)
  tenants.enter.mockImplementation(async (id: string) => useSession().set(sessionOf(id)))
  tenants.join.mockImplementation(async (id: string) => useSession().set(sessionOf(id)))
})

it('当前企业的邀请直接预览，邀请码不进页面地址和本机存储', async () => {
  const { scan, pending } = start('7', { step: 'none', name: '示例企业' })
  scanned(qr('7'))
  await scan()
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
  expect(pending.code).toEqual({ tenantId: '7', token: 'secret' })
  expect(JSON.stringify([...storage])).not.toContain('secret')
})

it.each([['switch', 'enter', '切换'], ['join', 'join', '加入']] as const)('其他企业的邀请：%s 后回首页，清缓存，再打开预览', async (step, method, action) => {
  const { scan, pending } = start(step === 'join' ? undefined : '7', { step, name: '示例园区' })
  queryClient.setQueryData(['spaces'], [])
  scanned(qr('8'))
  await scan()
  expect(uni.showModal.mock.calls[0]![0]).toMatchObject({ content: expect.stringContaining('“示例园区”'), confirmText: action })
  expect(tenants[method]).toHaveBeenCalledWith('8')
  expect(queryClient.getQueryCache().getAll()).toEqual([])
  expect(uni.switchTab.mock.invocationCallOrder[0]).toBeLessThan(uni.navigateTo.mock.invocationCallOrder[0]!)
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
  expect(pending.code?.token).toBe('secret')
})

it('查不到企业名称时写“另一家企业”', async () => {
  const { scan } = start('7', { step: 'join' })
  scanned(qr('8'))
  await scan()
  expect(uni.showModal.mock.calls[0]![0].content).toContain('“另一家企业”')
})

it('取消切换、企业停用、切换失败时都清掉邀请', async () => {
  const cancelled = start('7', { step: 'switch', name: '示例园区' })
  answers.modal = false
  scanned(qr('8'))
  await cancelled.scan()
  expect([tenants.enter.mock.calls.length, cancelled.pending.code]).toEqual([0, undefined])

  const disabled = start('7', { step: 'disabled', name: '示例园区' })
  scanned(qr('8'))
  await disabled.scan()
  expect(uni.showModal.mock.lastCall![0]).toMatchObject({ content: expect.stringContaining('已经停用'), showCancel: false })
  expect(disabled.pending.code).toBeUndefined()

  const failed = start('7', { step: 'join', name: '示例园区' })
  answers.modal = true
  tenants.join.mockRejectedValue(new ApiError('business', '这家企业不允许自助加入', 1))
  scanned(qr('8'))
  await failed.scan()
  expect(uni.showToast).toHaveBeenCalledWith({ title: '这家企业不允许自助加入', icon: 'none' })
  expect(failed.pending.code).toBeUndefined()
  expect(uni.navigateTo).not.toHaveBeenCalled()
})

it('退出登录和进入别的企业都会清掉邀请', () => {
  const { pending } = start('7')
  pending.set({ tenantId: '7', token: 'secret' })
  useSession().set(undefined)
  expect(pending.code).toBeUndefined()

  useSession().set(sessionOf('7'))
  pending.set({ tenantId: '8', token: 'secret' })
  useSession().set(sessionOf('9'))
  expect(pending.code).toBeUndefined()
  expect(uni.navigateTo).not.toHaveBeenCalled()
})

it('不是空间邀请时可以继续扫', async () => {
  const { scan } = start('7', { step: 'none' })
  scanned('https://example.com', qr('7'))
  await scan()
  expect(uni.showModal.mock.calls[0]![0].content).toBe('这不是空间邀请二维码')
  expect(uni.scanCode).toHaveBeenCalledTimes(2)
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
})

it('手动输入二维码的内容按扫码处理，其他当作当前企业的邀请码', async () => {
  const { enter, pending } = start('7', { step: 'none' })
  await enter(' code ')
  expect(pending.code).toEqual({ tenantId: '7', token: 'code' })
  expect(tenants.entryTo).not.toHaveBeenCalled()
  await enter(qr('7'))
  expect(tenants.entryTo).toHaveBeenCalledWith('7')
  expect(pending.code?.token).toBe('secret')
})

it('取消扫码没有提示；没有相机权限时去设置或者手动输入', async () => {
  const { scan } = start('7')
  scanned({ errMsg: 'scanCode:fail cancel' })
  await scan()
  expect([uni.showModal.mock.calls.length, uni.showToast.mock.calls.length]).toEqual([0, 0])

  scanned({ errMsg: 'scanCode:fail auth deny' })
  await scan()
  expect(uni.openSetting).toHaveBeenCalledOnce()

  answers.modal = false
  scanned({ errMsg: 'scanCode:fail auth deny' })
  await scan()
  expect(uni.navigateTo.mock.calls).toEqual([[{ url: '/pages-space/join/index' }]])
})

it('还没有企业时不提供手动输入', async () => {
  const { scan } = start(undefined)
  answers.modal = false
  scanned({ errMsg: 'scanCode:fail auth deny' }, { errMsg: 'scanCode:fail not supported' })
  await scan()
  await scan()
  expect(uni.navigateTo).not.toHaveBeenCalled()
  // 提示里也不能写“手动输入”
  expect(uni.showModal.mock.calls[0]![0].content).toBe('允许使用相机后才能扫码')
  expect(uni.showToast).toHaveBeenLastCalledWith({ title: '这台设备不能扫码', icon: 'none' })
})

it('首页空间按企业分开记', () => {
  const session = useSession()
  session.set(sessionOf('7'))
  const home = useHomeSpace()
  home.show('11')
  session.set(sessionOf('8'))
  expect(home.saved).toBeUndefined()
  home.show('21')
  session.set(sessionOf('7'))
  expect(home.saved).toBe('11')
  expect([storage.get('homeSpace.7'), storage.get('homeSpace.8')]).toEqual(['11', '21'])
  session.set(undefined)
  expect(home.saved).toBeUndefined()
})
