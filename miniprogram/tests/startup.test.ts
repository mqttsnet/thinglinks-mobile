import { beforeEach, expect, it, vi } from 'vitest'

const hooks = vi.hoisted(() => ({ error: undefined as unknown as (error: unknown) => void, rejection: undefined as unknown as (event: { reason: unknown }) => void }))
vi.mock('@dcloudio/uni-app', () => ({
  onError: (hook: typeof hooks.error) => { hooks.error = hook },
  onLoad: () => undefined,
  onUnhandledRejection: (hook: typeof hooks.rejection) => { hooks.rejection = hook },
}))

const storage = new Map<string, unknown>()
const uni = {
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  getStorageInfoSync: () => ({ keys: [] }),
  onNetworkStatusChange: () => undefined,
  offNetworkStatusChange: () => undefined,
  getNetworkType: () => undefined,
  switchTab: vi.fn(),
  navigateTo: vi.fn(),
  showToast: vi.fn(),
}
const manager = { debug: vi.fn(), info: vi.fn(), warn: vi.fn(), log: vi.fn() }
const getLogManager = vi.fn((_: object) => manager)
vi.stubGlobal('uni', uni)
vi.stubGlobal('wx', { getLogManager })

/** 环境在模块加载时就定下来，所以每次重新加载 */
async function load(env: Record<string, string> = {}) {
  vi.resetModules()
  for (const [key, value] of Object.entries(env)) vi.stubEnv(key, value)
  const [{ startup }, session, { log }, report, agreements, { watchSessionChange }, app] = await Promise.all([
    import('@/app/startup'),
    import('@/core/session'),
    import('@/core/log'),
    import('@/app/error-report'),
    import('@/features/auth/agreements'),
    import('@/app/session-change'),
    import('./support/app'),
  ])
  return { startup, ...session, log, ...report, ...agreements, watchSessionChange, ...app }
}

beforeEach(() => {
  vi.unstubAllEnvs()
  vi.clearAllMocks()
  storage.clear()
  for (const level of ['debug', 'info', 'warn', 'error'] as const) vi.spyOn(console, level).mockImplementation(() => undefined)
})

it('没有同意时当作没有登录，同意后恢复登录态并回首页', async () => {
  storage.set('thinglinks.session', { token: 't', refreshToken: 'r', tenantId: '7' })
  storage.set('thinglinks.privacyConsent', '1')
  const { startup, useSession, watchSessionChange, createTestApp } = await load({ VITE_POLICY_VERSION: '2' })
  startup.start()
  const { run } = createTestApp()
  run(() => {
    useSession().limit(() => startup.consented.value)
    watchSessionChange()
  })
  expect([startup.consented.value, useSession().session]).toEqual([false, undefined])

  startup.agree()
  expect(useSession().session?.tenantId).toBe('7')
  expect(uni.switchTab).toHaveBeenCalledOnce()

  // 退出登录不影响同意记录
  useSession().set(undefined)
  expect(storage.get('thinglinks.privacyConsent')).toBe('2')
})

it('开发环境输出调试日志，微信另外写一份到本机日志', async () => {
  const { startup, log } = await load({ VITE_ENV: 'dev' })
  startup.start()
  log.debug('t', 'token=abc')
  log.error('t', 'b')
  expect(getLogManager).toHaveBeenCalledWith({ level: 1 })
  expect(vi.mocked(console.debug).mock.calls).toEqual([['[t] token=***']])
  expect([manager.debug.mock.calls, manager.warn.mock.calls]).toEqual([[['[t] token=***']], [['[t] b']]])
})

it('正式环境不输出调试日志', async () => {
  const { startup, log } = await load({ VITE_ENV: 'prod' })
  startup.start()
  log.debug('t', 'a')
  log.info('t', 'b')
  expect([console.debug, manager.debug].map(item => vi.mocked(item).mock.calls.length)).toEqual([0, 0])
  expect(vi.mocked(console.info).mock.calls).toEqual([['[t] b']])
})

it('没有处理的错误各记一次，平台接口的错误能看清内容', async () => {
  const { startup, reportUncaughtErrors } = await load({ DEV: '' })
  startup.start()
  reportUncaughtErrors()
  hooks.error(new Error('password=abc'))
  hooks.error('MiniProgramError\nboom')
  hooks.rejection({ reason: { errMsg: 'login:fail' } })
  expect(vi.mocked(console.error).mock.calls.map(([text]) => text)).toEqual([
    '[crash] 记录错误：Error password=***',
    '[crash] 记录错误：MiniProgramError\nboom',
    '[crash] 记录错误：{"errMsg":"login:fail"}',
  ])
})

it('协议没有配置时提示，配置后打开，网址不进页面地址', async () => {
  const { openAgreement } = await load({ VITE_TERMS_URL: 'https://www.example.com/terms.html', VITE_PRIVACY_URL: '' })
  openAgreement('privacy')
  expect(uni.showToast).toHaveBeenCalledWith(expect.objectContaining({ title: '协议尚未配置' }))
  openAgreement('terms')
  expect(uni.navigateTo.mock.calls).toEqual([[{ url: '/pages-account/agreement/index?type=terms' }]])
})
