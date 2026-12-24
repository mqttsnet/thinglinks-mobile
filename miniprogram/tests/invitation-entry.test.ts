import type { Session } from '@/core/api-client'
import type { NotificationCheck } from '@/features/open/notification-target'
import type { TenantEntry } from '@/features/tenant/service'
import { QueryClient } from '@tanstack/vue-query'
import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { ApiError } from '@/core/api-client'
import { useSession } from '@/core/session'
import { parseOpenTarget } from '@/features/open/open-target'
import { usePendingTarget } from '@/features/open/pending-target'
import { useHomeSpace } from '@/features/space/home-space'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { takePreviewCode } from '@/features/space/invitation-preview'
import { watchOpenTargets } from '@/open-coordinator'
import { watchSessionChange } from '@/session-change'

const tenants = vi.hoisted(() => ({ entryTo: vi.fn(), enter: vi.fn(), join: vi.fn() }))
const access = vi.hoisted(() => ({ load: vi.fn() }))
const checkNotification = vi.hoisted(() => vi.fn())
vi.mock('@/client', () => ({ thinglinks: { tenants, access, checkNotification } }))

const storage = new Map<string, unknown>()
const answers = { modal: true }
const uni = {
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  getStorageInfoSync: () => ({ keys: [...storage.keys()] }),
  navigateTo: vi.fn(),
  switchTab: vi.fn(({ complete }: { complete?: () => void }) => complete?.()),
  showToast: vi.fn(),
  showLoading: vi.fn(),
  hideLoading: vi.fn(),
  showModal: vi.fn(async (_: { content: string }) => ({ confirm: answers.modal, cancel: !answers.modal })),
  scanCode: vi.fn(),
  openSetting: vi.fn(),
}
vi.stubGlobal('uni', uni)

const PREVIEW = expect.objectContaining({ url: '/pages-space/preview/index' })
const qr = (tenantId: string) => JSON.stringify({ scene: 'spaceInvitation', tenantId, token: 'secret' })
const notice = (tenantId: string) => parseOpenTarget(`thinglinks://notice?v=1&id=91&tenantId=${tenantId}&type=alarm`)!
const sessionOf = (tenantId?: string): Session => ({ token: `t-${tenantId}`, refreshToken: 'r', tenantId })
const scanned = (...results: (string | { errMsg: string })[]) => results.forEach(result => uni.scanCode.mockImplementationOnce(({ success, fail }) => typeof result === 'string' ? success({ result }) : fail(result)))
const toasts = () => uni.showToast.mock.calls.map(([{ title }]) => title)
/** 目标由 open-coordinator 在后面处理，等它做完 */
const settle = () => new Promise(resolve => setTimeout(resolve, 5))

let queryClient: QueryClient
let stop: (() => void) | undefined

function start(tenantId: string | undefined, entry?: Omit<TenantEntry, 'id'>) {
  if (entry) tenants.entryTo.mockImplementation(async (id: string) => ({ id, ...entry }))
  useSession().set(sessionOf(tenantId))
  queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  stop?.()
  stop = watchOpenTargets(createdPinia, queryClient, watchSessionChange(createdPinia, queryClient))
  const { scan, enter } = useInvitationEntry()
  return { enter, pending: usePendingTarget(), scan: async () => { await scan(); await settle() } }
}

let createdPinia: ReturnType<typeof createPinia>
beforeEach(() => {
  vi.clearAllMocks()
  uni.scanCode.mockReset()
  storage.clear()
  takePreviewCode()
  answers.modal = true
  createdPinia = createPinia()
  setActivePinia(createdPinia)
  access.load.mockResolvedValue({ isEmpty: false })
  tenants.enter.mockImplementation(async (id: string) => useSession().set(sessionOf(id)))
  tenants.join.mockImplementation(async (id: string) => useSession().set(sessionOf(id)))
})
afterEach(() => {
  stop?.()
  stop = undefined
})

it('当前企业的邀请直接预览，邀请码不进页面地址和本机存储，也只能取一次', async () => {
  const { scan, pending } = start('7')
  scanned(qr('7'))
  await scan()
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
  expect(JSON.stringify([uni.navigateTo.mock.calls, ...storage])).not.toContain('secret')
  expect(takePreviewCode()).toEqual({ tenantId: '7', token: 'secret' })
  expect([takePreviewCode(), pending.current]).toEqual([undefined, undefined])
  expect(tenants.entryTo).not.toHaveBeenCalled()
})

it.each([['switch', 'enter', '切换'], ['join', 'join', '加入']] as const)('其他企业的邀请：%s 后回首页，清缓存，再打开预览', async (step, method, action) => {
  const { scan } = start(step === 'join' ? undefined : '7', { step, name: '示例园区' })
  queryClient.setQueryData(['spaces'], [])
  scanned(qr('8'))
  await scan()
  expect(uni.showModal.mock.calls[0]![0]).toMatchObject({ content: expect.stringContaining('“示例园区”'), confirmText: action })
  expect(tenants[method]).toHaveBeenCalledWith('8')
  expect(queryClient.getQueryData(['spaces'])).toBeUndefined()
  expect(uni.switchTab.mock.invocationCallOrder[0]).toBeLessThan(uni.navigateTo.mock.invocationCallOrder[0]!)
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
  expect(takePreviewCode()?.token).toBe('secret')
})

it('切换后等回到首页、新企业的权限加载好，才打开预览', async () => {
  const { scan, pending } = start('7', { step: 'switch', name: '示例园区' })
  await settle()
  let arrive: (() => void) | undefined
  let loaded: ((value: object) => void) | undefined
  uni.switchTab.mockImplementationOnce(({ complete }) => { arrive = complete })
  access.load.mockImplementationOnce(() => new Promise((resolve) => { loaded = resolve }))
  scanned(qr('8'))
  await scan()
  expect(pending.current?.step).toBe('wait-access')
  loaded!({ isEmpty: false })
  await settle()
  expect([pending.current?.step, uni.navigateTo.mock.calls.length]).toEqual(['open', 0])
  arrive!()
  await settle()
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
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
  expect([tenants.enter.mock.calls.length, cancelled.pending.current]).toEqual([0, undefined])

  const disabled = start('7', { step: 'disabled', name: '示例园区' })
  scanned(qr('8'))
  await disabled.scan()
  expect(uni.showModal.mock.lastCall![0]).toMatchObject({ content: expect.stringContaining('已经停用'), showCancel: false })
  expect(disabled.pending.current).toBeUndefined()

  const failed = start('7', { step: 'join', name: '示例园区' })
  answers.modal = true
  tenants.join.mockRejectedValue(new ApiError('business', '这家企业不允许自助加入', 1))
  scanned(qr('8'))
  await failed.scan()
  expect(toasts()).toEqual(['这家企业不允许自助加入'])
  expect(failed.pending.current).toBeUndefined()
  expect(uni.navigateTo).not.toHaveBeenCalled()
})

it('退出登录和进入别的企业都会清掉邀请', async () => {
  const { pending } = start('7', { step: 'switch' })
  // 停在询问要不要切换
  uni.showModal.mockImplementation(() => new Promise(() => undefined))
  pending.offer(parseOpenTarget(qr('8'))!)
  await settle()
  useSession().set(undefined)
  expect(pending.current).toBeUndefined()

  useSession().set(sessionOf('7'))
  pending.offer(parseOpenTarget(qr('8'))!)
  useSession().set(sessionOf('9'))
  await settle()
  expect(pending.current).toBeUndefined()
  expect(uni.navigateTo).not.toHaveBeenCalled()
  uni.showModal.mockImplementation(async () => ({ confirm: answers.modal, cancel: !answers.modal }))
})

it('询问时又扫了别的，原来的不再继续', async () => {
  const { pending } = start('7', { step: 'switch', name: '示例园区' })
  let answer: ((result: { confirm: boolean, cancel: boolean }) => void) | undefined
  uni.showModal.mockImplementationOnce(() => new Promise((resolve) => { answer = resolve }))
  pending.offer(parseOpenTarget(qr('8'))!)
  await settle()
  pending.offer(parseOpenTarget(qr('7'))!)
  answer!({ confirm: true, cancel: false })
  await settle()
  expect(tenants.enter).not.toHaveBeenCalled()
  expect(takePreviewCode()?.tenantId).toBe('7')
})

it('不是空间邀请时可以继续扫', async () => {
  const { scan } = start('7')
  scanned('https://example.com', qr('7'))
  await scan()
  expect(uni.showModal.mock.calls[0]![0].content).toBe('不认识这个二维码')
  expect(uni.scanCode).toHaveBeenCalledTimes(2)
  expect(uni.navigateTo.mock.calls).toEqual([[PREVIEW]])
})

it('手动输入二维码的内容按扫码处理，其他当作当前企业的邀请码', async () => {
  const { enter } = start('7', { step: 'switch' })
  enter(' code ')
  expect(takePreviewCode()).toEqual({ tenantId: '7', token: 'code' })
  enter(qr('7'))
  await settle()
  expect(takePreviewCode()?.token).toBe('secret')
  enter(qr('8'))
  await settle()
  expect(tenants.entryTo).toHaveBeenCalledWith('8')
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
  expect(uni.showToast).toHaveBeenLastCalledWith(expect.objectContaining({ title: '这台设备不能扫码' }))
})

it('设备绑定码只提示即将支持，不切换企业', async () => {
  const { scan, pending } = start('7', { step: 'switch' })
  const claim = (tenantId: string) => JSON.stringify({ scene: 'deviceClaim', tenantId, code: 'ABCD23456789' })
  scanned(claim('7'), claim('8'))
  await scan()
  await scan()
  expect(toasts()).toEqual(['即将支持添加设备', '即将支持添加设备'])
  expect([tenants.entryTo.mock.calls.length, pending.current]).toEqual([0, undefined])
})

it.each<[NotificationCheck | Error, string]>([
  ['not-mine', '这条通知属于另一个账号'],
  ['unsupported', '消息功能即将支持'],
  [new ApiError('offline', '网络连接失败，请稍后重试'), '网络连接失败，请稍后重试'],
])('通知不能确认是本人的（%s）：说明原因，不切换企业', async (result, message) => {
  const { pending } = start('7', { step: 'switch' })
  if (result instanceof Error) checkNotification.mockRejectedValue(result)
  else checkNotification.mockResolvedValue(result)
  pending.offer(notice('8'))
  await settle()
  expect([toasts(), pending.current, tenants.entryTo.mock.calls.length]).toEqual([[message], undefined, 0])
})

it('本人的通知：不用再问就切换企业，已经不在那家企业时不会自动加入', async () => {
  checkNotification.mockResolvedValue('mine')
  const { pending } = start('7', { step: 'switch', name: '示例园区' })
  pending.offer(notice('8'))
  await settle()
  expect(uni.showModal).not.toHaveBeenCalled()
  expect(tenants.enter).toHaveBeenCalledWith('8')
  expect(toasts()).toEqual(expect.arrayContaining(['已切换到示例园区', '消息功能即将支持']))

  tenants.entryTo.mockResolvedValue({ id: '9', step: 'join' })
  pending.offer(notice('9'))
  await settle()
  expect([tenants.join.mock.calls.length, pending.current, toasts().slice(-1)]).toEqual([0, undefined, ['你已经不在这家企业']])
})

it('登录失效后通知留着，重新登录要重新确认', async () => {
  checkNotification.mockResolvedValue('mine')
  const { pending } = start('7')
  access.load.mockImplementation(() => new Promise(() => undefined))
  useSession().set(undefined)
  useSession().set(sessionOf('7'))
  pending.offer(notice('7'))
  await settle()
  expect(pending.current?.step).toBe('wait-access')
  useSession().set(undefined, true)
  expect(pending.current?.step).toBe('sign-in')
  useSession().set(sessionOf('7'))
  expect(pending.current?.step).toBe('confirm')
  await settle()
  expect(checkNotification).toHaveBeenCalledTimes(2)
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
