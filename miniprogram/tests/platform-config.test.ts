import type { HttpRequest } from '@/core/api-client'
import type { DictData } from '@/features/dict/dict-item'
import type { Router } from '@/features/menu/menus'
import { expect, it } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { dateTimeOf } from '@/core/date-time'
import { language } from '@/core/i18n'
import { LANGUAGES, resolveLanguage } from '@/core/language'
import { dictTextOf, dictToneOf, isDictEnabled } from '@/features/dict/dict-item'
import { menusOf } from '@/features/menu/menus'
import { createThingLinks } from '@/thinglinks'
import dateTimes from '../../contracts/cases/date-times.json'
import dictItems from '../../contracts/cases/dict-items.json'
import languages from '../../contracts/cases/languages.json'
import menus from '../../contracts/cases/menus.json'

it.each(menus)('菜单：$name', ({ codes, routers, tabs, entries }) => {
  const actual = menusOf((routers ?? undefined) as Router[] | undefined, codes)
  const shown = (list: typeof actual.tabs) => list.map(({ resource, ...menu }) => menu)
  expect([shown(actual.tabs), shown(actual.entries)]).toEqual([tabs, entries])
})

it.each(dictItems)('字典：$name', ({ data, language, text, tone, enabled }) => {
  const item: DictData = data
  expect([dictTextOf(item, language), dictToneOf(item), isDictEnabled(item)]).toEqual([text, tone === 'normal' ? 'neutral' : tone, enabled])
})

it.each(languages)('语言：$name', ({ chosen, system, language }) => expect(resolveLanguage(chosen, system)).toBe(language))

it.each(dateTimes)('时间：$name', ({ text, ...expected }) => {
  const actual = LANGUAGES.map((code) => {
    language.value = code
    return [code, dateTimeOf(text)]
  })
  language.value = 'zh-CN'
  expect(Object.fromEntries(actual)).toEqual({ 'zh-CN': expected['zh-CN'], 'en-US': expected['en-US'] })
})

function thinglinks(reply: (request: HttpRequest) => unknown) {
  const store = { get: () => ({ token: 't', refreshToken: 'r', tenantId: '7' }), set: () => undefined }
  return createThingLinks({
    store,
    request: createApiClient({ baseUrl: '', authorization: 'x', store, transport: async request => ({ status: 200, body: { code: 0, data: reply(request) } }) }),
  })
}

it('菜单配置取不到时用自带的，不影响权限', async () => {
  const access = await thinglinks(({ url }) => {
    if (url.startsWith('/mobile/anyone/bootstrap')) return { resources: ['mobile:alarm', 'mobile:home'] }
    throw new Error('offline')
  }).access.load()
  expect(access.menus.tabs.map(({ code }) => code)).toEqual(['mobile:home', 'mobile:alarm'])
})
