import type { HttpRequest } from '@/core/api-client'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { computed, nextTick } from 'vue'
import { createApiClient } from '@/core/api-client'
import { dateTimeOf } from '@/core/date-time'
import { language, t } from '@/core/i18n'
import { usePageTitle } from '@/navigation'
import { useLanguage } from '@/platform/language'
import { createTestApp, network } from './support/app'

const page = vi.hoisted(() => ({ show: [] as (() => void)[], hide: [] as (() => void)[] }))
vi.mock('@dcloudio/uni-app', () => ({ onLoad: () => undefined, onShow: (hook: () => void) => page.show.push(hook), onHide: (hook: () => void) => page.hide.push(hook) }))

const storage = new Map<string, unknown>()
const system = { language: 'zh_CN' }
const uni = {
  ...network,
  getStorageSync: (key: string) => storage.get(key) ?? '',
  setStorageSync: (key: string, value: unknown) => { storage.set(key, value) },
  removeStorageSync: (key: string) => { storage.delete(key) },
  getAppBaseInfo: () => system,
  setNavigationBarTitle: vi.fn(),
}
vi.stubGlobal('uni', uni)
const setting = () => createTestApp().run(useLanguage)

beforeEach(() => {
  storage.clear()
  system.language = 'zh_CN'
})
afterEach(() => { language.value = 'zh-CN' })

it('默认跟随系统；选过的马上生效，重新打开还在；改回跟随系统就清掉', () => {
  system.language = 'en'
  const settings = setting()
  const text = computed(() => t('tab.home'))
  expect([settings.chosen, text.value]).toEqual([undefined, 'Home'])
  settings.choose('zh-CN')
  expect([text.value, storage.get('thinglinks.language')]).toEqual(['首页', 'zh-CN'])
  language.value = 'en-US'
  expect([setting().chosen, text.value]).toEqual(['zh-CN', '首页'])
  settings.choose(undefined)
  expect([text.value, storage.has('thinglinks.language')]).toEqual(['Home', false])
})

it('请求带上语言，请求层自己的提示也按语言', async () => {
  const sent: HttpRequest[] = []
  const request = createApiClient({ baseUrl: '', authorization: 'x', store: { get: () => undefined, set: () => undefined }, transport: async (input) => {
    sent.push(input)
    throw new Error('offline')
  } })
  await expect(request('POST', '/a')).rejects.toThrow('网络连接失败，请稍后重试')
  language.value = 'en-US'
  await expect(request('POST', '/oauth/anyTenant/login')).rejects.toThrow('No connection. Try again later')
  expect(sent.map(({ headers }) => headers.Locale)).toEqual(['zh-CN', 'en-US'])
})

it('时间按语言显示，看不懂的原样显示', () => {
  const texts = () => ['2026-12-04 20:05:09', '2026-13-04 20:05:09', ''].map(dateTimeOf)
  expect(texts()).toEqual(['2026-12-04 20:05', '2026-13-04 20:05:09', ''])
  language.value = 'en-US'
  expect(texts()[0]).toBe('Dec 4, 2026, 20:05')
})

it('页面标题跟着语言变；在后台的页面不改，否则会改到正在看的页面', async () => {
  createTestApp().run(() => usePageTitle(() => t('tab.home')))
  const titles = () => uni.setNavigationBarTitle.mock.calls.map(([{ title }]) => title)
  expect(titles()).toEqual([])
  page.show.forEach(hook => hook())
  await nextTick()
  page.hide.forEach(hook => hook())
  language.value = 'en-US'
  await nextTick()
  expect(titles()).toEqual(['首页'])
  page.show.forEach(hook => hook())
  await nextTick()
  expect(titles()).toEqual(['首页', 'Home'])
})
