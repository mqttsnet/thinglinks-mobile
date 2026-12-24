import type { Session } from '@/core/api-client'
import type { AppResource } from '@/core/generated/app-resources'
import type { Router } from '@/features/menu/menus'
import { beforeEach, expect, expectTypeOf, it, vi } from 'vitest'
import { nextTick } from 'vue'
import { MENU_PAGES, useMenuPages } from '@/app/menu-pages'
import { APP_MENUS } from '@/core/generated/app-resources'
import { language } from '@/core/i18n'
import { useSession } from '@/core/session'
import { createAccess } from '@/features/access/access'
import { accessKey } from '@/features/access/queries'
import { menusOf } from '@/features/menu/menus'
import { createTestApp, network } from './support/app'

const storage = new Map<string, unknown>()
const uni = {
  ...network,
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  getStorageInfoSync: () => ({ keys: [...storage.keys()] }),
  switchTab: vi.fn(),
}
vi.stubGlobal('uni', uni)
let pages: string[] = []
vi.stubGlobal('getCurrentPages', () => pages.map(route => ({ route: `${route}/index` })))

const ALL = APP_MENUS.map(({ code }) => code)
const router = (code: string, name = '', extra: Partial<Router> = {}): Router => ({ code, name, openWith: '01', ...extra })
const accessOf = (routers?: Router[], codes: readonly string[] = ALL) => createAccess(codes, menusOf(routers, codes))
const load = vi.fn()
const settle = () => new Promise(resolve => setTimeout(resolve, 5))
const switched = () => uni.switchTab.mock.calls.map(([{ url }]) => url)

async function start(session: Partial<Session> | null = { tenantId: '7' }) {
  const app = createTestApp({ access: { load } })
  const menus = app.run(() => {
    useSession().set(session ? { token: 't', refreshToken: 'r', ...session } : undefined)
    return useMenuPages()
  })
  await settle()
  return { menus, reload: async () => { await app.queryClient.invalidateQueries({ queryKey: accessKey }) } }
}
const texts = (items: { text: string }[]) => items.map(({ text }) => text)

beforeEach(() => {
  vi.clearAllMocks()
  storage.clear()
  pages = ['pages/home']
  language.value = 'zh-CN'
})

it('每个菜单都登记了页面，标签页和入口的位置和平台一致', () => {
  expect(APP_MENUS.map(({ code }) => [code, MENU_PAGES[code]?.page.includes('/') ? 'entry' : 'tab'])).toEqual(APP_MENUS.map(({ code, place }) => [code, place]))
})

it('标签和入口按平台的顺序，名称和图标用管理员改过的，“我的”在最后', async () => {
  load.mockResolvedValue(accessOf([router('mobile:device', '我的设备', { meta: { icon: 'chip' } }), router('mobile:space', '场地'), router('mobile:home', '首页', { meta: { icon: 'none-such' } })]))
  const { menus } = await start()
  expect(menus.tabs).toEqual([
    { page: 'devices', text: '我的设备', icon: 'i-tl-chip' },
    { page: 'home', text: '首页', icon: 'i-tl-home' },
    { page: 'me', text: '我的', icon: 'i-tl-user' },
  ])
  expect(menus.entries).toEqual([{ page: 'space/list', text: '场地', icon: 'i-tl-layers' }])
  expect([menus.titleOf('devices'), menus.titleOf('space/list'), menus.titleOf('alarms')]).toEqual(['我的设备', '场地', undefined])
  // 没有改过的跟着语言变
  language.value = 'en-US'
  expect(texts(menus.tabs)).toEqual(['我的设备', 'Home', 'Me'])
})

it('首页被隐藏时，有权限也当作没有首页', () => {
  const hidden = accessOf([router('mobile:home', '首页', { meta: { hideMenu: true } }), router('mobile:device')])
  expect([hidden.has('mobile:home'), hidden.hasHome, accessOf().hasHome, accessOf(undefined, ['mobile:space']).hasHome]).toEqual([true, false, true, false])
})

it('网页菜单先不显示', async () => {
  load.mockResolvedValue(accessOf([router('mobile:home'), router('help', '帮助', { openWith: '03', link: 'https://example.com' })]))
  expect((await start()).menus.entries).toEqual([])
})

it('没有登录或者没有企业时只有首页和“我的”', async () => {
  for (const session of [null, {}]) expect(texts((await start(session)).menus.tabs)).toEqual(['首页', '我的'])
  expect(load).not.toHaveBeenCalled()
})

it('权限还没有取到时用上次的菜单，第一次用全部的；每家企业分开', async () => {
  load.mockImplementation(() => new Promise(() => undefined))
  expect(texts((await start()).menus.tabs)).toEqual(['首页', '设备', '告警', '我的'])
  load.mockResolvedValueOnce(accessOf([router('mobile:alarm', '报警')]))
  expect(texts((await start()).menus.tabs)).toEqual(['报警', '我的'])
  expect(texts((await start()).menus.tabs)).toEqual(['报警', '我的'])
  expect(texts((await start({ tenantId: '8' })).menus.tabs)).toEqual(['首页', '设备', '告警', '我的'])
})

it('正在看的标签被收回时回到第一个；上面还有页面时先不打断，回来再离开', async () => {
  load.mockResolvedValue(accessOf())
  const { menus, reload } = await start()
  pages = ['pages/alarms', 'pages-space/detail']
  load.mockResolvedValue(accessOf(undefined, ['mobile:device'] satisfies AppResource[]))
  await reload()
  await nextTick()
  expect(switched()).toEqual([])
  pages = ['pages/alarms']
  menus.leaveWithdrawn()
  expect(switched()).toEqual(['/pages/devices/index'])

  pages = ['pages/devices']
  menus.leaveWithdrawn()
  load.mockResolvedValue(accessOf(undefined, []))
  await reload()
  expect(switched()).toEqual(['/pages/devices/index', '/pages/me/index'])
  expect(texts(menus.tabs)).toEqual(['我的'])
})

it('登录态有类型，不能悄悄变成 any', () => {
  expectTypeOf<ReturnType<typeof useSession>['session']>().toEqualTypeOf<Session | undefined>()
})
