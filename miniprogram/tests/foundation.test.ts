import type { CrashReport } from '@/core/monitoring'
import type { StartupPhase } from '@/core/startup'
import { afterEach, expect, it } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { environmentOf, isEnvironmentVisible } from '@/core/environment'
import { installLog, log } from '@/core/log'
import { analytics, crashReporter } from '@/core/monitoring'
import { createStartupRegistry } from '@/core/startup'
import redactions from '../../contracts/cases/log-redaction.json'
import startups from '../../contracts/cases/startup.json'

const record = () => {
  const logs: string[] = []
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`))
  return logs
}

afterEach(() => {
  installLog(undefined)
  crashReporter.setUser(undefined)
  crashReporter.install(undefined)
  analytics.install(undefined)
})

it.each(redactions)('日志脱敏：$name', ({ text, expected }) => {
  const logs = record()
  log.info('t', text)
  expect(logs).toEqual([`info t ${expected}`])
})

it.each(startups)('初始化登记：$name', ({ policy, saved, steps, failing, ran, consented, savedAfter }) => {
  let current = saved ?? undefined
  const actual: string[] = []
  const registry = createStartupRegistry({ load: () => current, save: (version) => { current = version } }, policy)
  for (const [step, name, phase] of steps) {
    if (step === 'start') registry.start()
    else if (step === 'agree') registry.agree()
    else registry.register(name!, phase as StartupPhase, () => {
      actual.push(name!)
      if ((failing as string[]).includes(name!)) throw new Error('failed')
    })
  }
  expect([actual, registry.consented.value, current ?? null]).toEqual([ran, consented, savedAfter])
})

it('低于最低级别的日志不输出', () => {
  const logs: string[] = []
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`), 'info')
  log.debug('t', 'a')
  log.error('t', 'b', new TypeError('token=abc'))
  expect(logs).toEqual(['error t b：TypeError token=***'])
})

it('崩溃收集装上之前的用户要补上，错误不补', () => {
  const reports: CrashReport[] = []
  const users: unknown[] = []
  crashReporter.setUser('1')
  crashReporter.record(new Error('early'))
  crashReporter.install({ record: report => reports.push(report), setUser: id => users.push(id) })
  crashReporter.record(new Error('password=abc'), { mobile: '13800000000' })
  expect(users).toEqual(['1'])
  expect(reports).toMatchObject([{ message: 'password=***', context: { mobile: '138****0000' } }])
  expect(reports[0]!.stack).not.toContain('abc')
})

it('埋点只接受合规的名称', () => {
  const events: unknown[] = []
  analytics.track('early')
  analytics.install((event, properties) => events.push([event, properties]))
  analytics.track('Bad-Name')
  analytics.track('bind_device', { Mobile: 'x' })
  analytics.track('bind_device', { from: '13800000000' })
  analytics.screen('home')
  expect(events).toEqual([['bind_device', { from: '138****0000' }], ['screen_view', { screen: 'home' }]])
})

it('环境名称写错时报错，只有正式环境不显示标识', () => {
  expect(() => environmentOf('staging')).toThrow()
  expect((['dev', 'test', 'prod'] as const).map(code => isEnvironmentVisible(environmentOf(code)))).toEqual([true, true, false])
})

it('请求失败时记一条，不含参数和返回内容', async () => {
  const logs = record()
  const request = createApiClient({ baseUrl: '', authorization: 'x', store: { get: () => undefined, set: () => undefined }, transport: async () => ({ status: 200, body: { code: 100300001, msg: '示范园不存在' } }) })
  await expect(request('GET', '/mobile/space/11', { query: { keyword: '示范' } })).rejects.toMatchObject({ kind: 'business' })
  expect(logs).toEqual(['warn network GET /mobile/space/11 business 100300001'])
})
