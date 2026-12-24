import type { OpenTarget } from '@/features/open/open-target'
import { expect, it, vi } from 'vitest'
import { installLog } from '@/core/log'
import { parseLaunchLink, parseOpenTarget } from '@/features/open/open-target'
import { createPendingTarget } from '@/features/open/pending-target'
import targets from '../../contracts/cases/open-targets.json'
import pendings from '../../contracts/cases/pending-target.json'

vi.mock('@/client', () => ({ realtime: { run: () => () => undefined } }))
vi.stubGlobal('uni', { getStorageSync: () => '' })
const { createLinkReceiver } = await import('@/app-lifecycle')

/** 换成和共用用例一样的写法 */
function describeTarget(target: OpenTarget | undefined) {
  switch (target?.type) {
    case undefined: return null
    case 'messages': return { type: 'messages' }
    case 'invitation': return { type: 'invitation', tenantId: target.tenantId, value: target.code.token }
    case 'device-claim': return { type: 'device-claim', tenantId: target.tenantId, value: target.code }
    case 'notification': return { type: 'notification', tenantId: target.tenantId, value: target.notification.id, notificationType: target.notification.type }
  }
}

it.each(targets)('识别目标：$name', ({ text, target }) => expect(describeTarget(parseOpenTarget(text))).toEqual(target))

it('用途和链接名称正好是对象自带的名称时，也算不认识', () => {
  for (const name of ['constructor', 'toString', '__proto__']) {
    expect(parseOpenTarget(`thinglinks://${name}?v=1`)).toBeUndefined()
    expect(parseOpenTarget(JSON.stringify({ scene: name }))).toBeUndefined()
  }
})

const NOTICE = 'thinglinks://notice?v=1&id=91&tenantId=7&type=alarm'

it('启动参数里的链接，解码过和没有解码的都认识', () => {
  for (const link of [NOTICE, encodeURIComponent(NOTICE)]) expect(parseLaunchLink(link)).toMatchObject({ type: 'notification', tenantId: '7' })
  expect(parseLaunchLink('%E0%A4%A')).toBeUndefined()
})

it('同一个启动参数只处理一次，不认识的只记日志，不记原文', () => {
  const logs: string[] = []
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`))
  const offer = vi.fn()
  const receive = createLinkReceiver(offer)
  receive(undefined)
  receive(NOTICE)
  receive(NOTICE)
  receive('https://example.com/?secret=1')
  expect(offer).toHaveBeenCalledOnce()
  expect(logs).toEqual(['info link 收到不认识的链接'])
  installLog(undefined)
})

const targetOf = ([, type, tenantId = '']: string[]): OpenTarget => {
  if (type === 'notification') return { type, tenantId, notification: { id: '91', tenantId, bindingId: 'b', type: 'alarm' } }
  return type === 'invitation' ? { type, tenantId, code: { tenantId, token: 't' } } : { type: 'messages' }
}

it.each(pendings)('暂存目标：$name', ({ session, events, steps }) => {
  const sessionOf = (tenantId?: string | null) => ({ token: 't', refreshToken: 'r', tenantId: tenantId ?? undefined })
  const pending = createPendingTarget(session ? sessionOf(session.tenantId) : undefined)
  const actual = (events as string[][]).map((event) => {
    switch (event[0]) {
      case 'offer': pending.offer(targetOf(event)); break
      case 'confirm': pending.confirm(); break
      case 'clear': pending.clear(); break
      case 'take': pending.take(); break
      case 'access': pending.onAccess(true); break
      case 'sign-in':
      case 'tenant': pending.onSession(sessionOf(event[1]), false); break
      case 'sign-out': pending.onSession(undefined, false); break
      case 'expire': pending.onSession(undefined, true); break
      default: throw new Error(`没有实现的事件：${event[0]}`)
    }
    return pending.current.value?.step ?? null
  })
  expect(actual).toEqual(steps)
})
