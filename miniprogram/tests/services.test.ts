import type { HttpRequest, Session } from '@/core/api-client'
import type { HttpReply } from '@/core/api-error'
import { expect, it, vi } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { createThingLinks } from '@/thinglinks'

const ok = (data: unknown): HttpReply => ({ status: 200, body: { code: 0, data } })

function setup(reply: (request: HttpRequest) => HttpReply, session?: Session) {
  const state = { session, paths: [] as string[], forbidden: 0 }
  const store = { get: () => state.session, set: (next: Session | undefined) => { state.session = next } }
  const request = createApiClient({
    onForbidden: () => { state.forbidden++ },
    baseUrl: '',
    authorization: 'client',
    store,
    transport: async (input) => {
      state.paths.push(input.url)
      return reply(input)
    },
  })
  return { state, thinglinks: createThingLinks({ request, store }) }
}

it('断网时也能退出登录', async () => {
  const { state, thinglinks } = setup(() => { throw new Error('offline') }, { token: 't', refreshToken: 'r' })
  await thinglinks.auth.signOut()
  expect(state.session).toBeUndefined()
})

it('加入企业后直接进入', async () => {
  const { state, thinglinks } = setup(({ url }) => ok(url.includes('switchTenantAndOrg') ? { token: 'new', refreshToken: 'r2', tenantId: '8' } : true), { token: 't', refreshToken: 'r' })
  await thinglinks.tenants.join('8')
  expect(state.paths).toEqual(['/base/anyone/joinTenant?tenantId=8', '/oauth/anyone/switchTenantAndOrg?tenantId=8'])
  expect(state.session).toEqual({ token: 'new', refreshToken: 'r2', tenantId: '8' })
})

it('第一次用微信登录要先绑定手机号', async () => {
  const { state, thinglinks } = setup(({ url }) => ok(url.endsWith('/social/bind') ? { token: 'new', refreshToken: 'r2', tenantId: null } : { token: null, bindTicket: 'ticket', bindExpire: '600' }))
  expect(await thinglinks.auth.signInWithWechat('app', 'code')).toMatchObject({ bindTicket: 'ticket' })
  expect(state.session).toBeUndefined()
  await thinglinks.auth.bindWechat('ticket', 'phone')
  expect(state.session).toEqual({ token: 'new', refreshToken: 'r2' })
})

it('后台没有启用微信小程序时不提供微信登录', async () => {
  const { thinglinks } = setup(() => ok({ autoRegister: true, socialApps: [{ platform: 'WECHAT_WEB', appId: 'web' }] }))
  expect(await thinglinks.auth.wechatApp()).toBeUndefined()
})

it('没有资源权限时通知重新获取，只要求登录的接口除外', async () => {
  const { state, thinglinks } = setup(() => ({ status: 403, body: { code: 403, msg: 'no' } }), { token: 't', refreshToken: 'r', tenantId: '7' })
  await expect(thinglinks.access.load()).rejects.toMatchObject({ kind: 'forbidden' })
  expect(state.forbidden).toBe(0)
  await expect(thinglinks.spaces.create('示范园')).rejects.toMatchObject({ kind: 'forbidden' })
  expect(state.forbidden).toBe(1)
})

it('服务端迟迟不答复时也能退出登录', async () => {
  vi.useFakeTimers()
  const state: { session?: Session } = { session: { token: 't', refreshToken: 'r' } }
  const store = { get: () => state.session, set: (next: Session | undefined) => { state.session = next } }
  const request = createApiClient({ baseUrl: '', authorization: 'client', store, transport: () => new Promise(() => undefined) })
  const done = createThingLinks({ request, store }).auth.signOut()
  await vi.advanceTimersByTimeAsync(3_000)
  await done
  expect(state.session).toBeUndefined()
  vi.useRealTimers()
})

it('登录失效时说明原因，自己退出时不说', async () => {
  let expired = 0
  const state: { session?: Session } = { session: { token: 't', refreshToken: 'r' } }
  const store = { get: () => state.session, set: (next: Session | undefined) => { state.session = next } }
  const request = createApiClient({ baseUrl: '', authorization: 'client', store, onExpired: () => { expired++ }, transport: async () => ({ status: 401, body: { code: 40001 } }) })
  const thinglinks = createThingLinks({ request, store })
  await expect(thinglinks.users.me()).rejects.toMatchObject({ kind: 'signed-out' })
  expect([state.session, expired]).toEqual([undefined, 1])
  await thinglinks.auth.signOut()
  expect(expired).toBe(1)
})
