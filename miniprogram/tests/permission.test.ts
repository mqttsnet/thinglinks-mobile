import type { SystemPermission } from '@/platform/permission'
import { createRenderer } from '@vue/runtime-core'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { installLog } from '@/core/log'
import { permissions } from '@/platform/permission'
import { usePermissionGate } from '@/ui/permission-gate/use-permission-gate'

const platform = vi.hoisted(() => ({ name: 'weixin' as string | undefined }))
vi.mock('@/platform/login', () => ({ loginProvider: () => platform.name }))

let authSetting: Record<string, boolean>
let system: Record<string, unknown>
/** 用户在弹窗里的选择 */
let answer: boolean
let logs: string[]
const appShow = new Set<() => void>()

const uni = {
  getSetting: vi.fn(async () => ({ authSetting })),
  getAppAuthorizeSetting: () => system,
  authorize: vi.fn(async ({ scope }: { scope: string }) => {
    authSetting[scope] = answer
    if (!answer) throw Object.assign(new Error('denied'), { errMsg: 'authorize:fail auth deny' })
  }),
  openSetting: vi.fn(async (_: object) => { authSetting = { 'scope.camera': true, 'camera': true } }),
  openAppAuthorizeSetting: vi.fn(async (_: object) => undefined) as unknown,
  onAppShow: (listener: () => void) => appShow.add(listener),
  offAppShow: (listener: () => void) => appShow.delete(listener),
}

beforeEach(() => {
  vi.clearAllMocks()
  vi.stubGlobal('uni', { ...uni })
  Object.assign(platform, { name: 'weixin' })
  authSetting = {}
  system = { cameraAuthorized: 'authorized' }
  answer = true
  logs = []
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`))
})
afterEach(() => installLog(undefined))

it.each([
  ['没有问过', {}, 'authorized', 'denied'],
  ['已经允许', { 'scope.camera': true }, 'authorized', 'granted'],
  ['拒绝过', { 'scope.camera': false }, 'authorized', 'blocked'],
  ['系统没有允许宿主 App', { 'scope.camera': true }, 'denied', 'blocked'],
])('相机：%s', async (_, setting, cameraAuthorized, expected) => {
  authSetting = setting as Record<string, boolean>
  system = { cameraAuthorized }
  expect(await permissions.status('camera')).toBe(expected)
  expect(uni.authorize).not.toHaveBeenCalled()
})

it('可以申请时才弹窗，结果以重新查到的为准', async () => {
  expect(await permissions.request('camera')).toBe('granted')
  authSetting = {}
  answer = false
  expect(await permissions.request('camera')).toBe('blocked')
  // 已经拒绝过，再申请平台也不会弹窗
  expect(await permissions.request('camera')).toBe('blocked')
  expect(uni.authorize).toHaveBeenCalledTimes(2)
})

it('支付宝没有单独申请的接口，由调用功能时询问', async () => {
  platform.name = 'alipay'
  expect(await permissions.request('camera')).toBe('granted')
  authSetting = { camera: false }
  expect(await permissions.request('camera')).toBe('blocked')
  expect(uni.authorize).not.toHaveBeenCalled()
})

it('没有声明的权限和不支持的平台返回 unsupported，并记日志', async () => {
  const others: SystemPermission[] = ['photos', 'location', 'microphone', 'bluetooth', 'notifications']
  for (const permission of others) expect([await permissions.status(permission), await permissions.request(permission)]).toEqual(['unsupported', 'unsupported'])
  expect(logs).toHaveLength(others.length * 2)
  expect(uni.authorize).not.toHaveBeenCalled()

  platform.name = undefined
  expect(await permissions.status('camera')).toBe('unsupported')
})

it('平台接口失败时不抛错，可以再试', async () => {
  uni.getSetting.mockRejectedValueOnce({ errMsg: 'getSetting:fail' })
  expect(await permissions.status('camera')).toBe('denied')
  expect(logs[0]).toContain('getSetting:fail')
})

it('系统没有允许时去系统设置，低版本没有这个接口时去小程序设置', async () => {
  await permissions.openSettings('camera')
  expect(uni.openSetting).toHaveBeenCalledOnce()
  system = { cameraAuthorized: 'denied' }
  await permissions.openSettings('camera')
  expect(uni.openAppAuthorizeSetting).toHaveBeenCalledOnce()
  vi.stubGlobal('uni', { ...uni, openAppAuthorizeSetting: undefined })
  await permissions.openSettings('camera')
  expect(uni.openSetting).toHaveBeenCalledTimes(2)
})

it('permission-gate：先查询，拒绝后去设置，回来自动重新查询', async () => {
  // 只要生命周期，不需要真的界面
  const { createApp } = createRenderer<object, object>({ createComment: () => ({}), insert: () => undefined, remove: () => undefined, parentNode: () => null, nextSibling: () => null } as never)
  let gate!: ReturnType<typeof usePermissionGate>
  const app = createApp({ setup: () => { gate = usePermissionGate('camera') }, render: () => null })
  app.mount({})
  await vi.waitFor(() => expect(gate.status.value).toBe('denied'))
  expect(uni.authorize).not.toHaveBeenCalled()

  answer = false
  await gate.resolve()
  expect(gate.status.value).toBe('blocked')
  await gate.resolve()
  expect(gate.status.value).toBe('granted')

  authSetting = { 'scope.camera': false }
  appShow.forEach(listener => listener())
  await vi.waitFor(() => expect(gate.status.value).toBe('blocked'))
  app.unmount()
  expect(appShow.size).toBe(0)
})
