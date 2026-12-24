import type { HttpRequest, Session } from '@/core/api-client'
import type { HttpReply } from '@/core/api-error'
import { expect, it } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { base64 } from '@/core/base64'

const expired: HttpReply = { status: 401, body: { code: 11013, msg: 'expired' } }
const ok = (data: unknown): HttpReply => ({ status: 200, body: { code: 0, data } })

function setup(handler: (request: HttpRequest) => HttpReply, initial: Session | undefined = { token: 'old', refreshToken: 'refresh-1', tenantId: '7' }) {
  const state = { session: initial as Session | undefined }
  const request = createApiClient({
    baseUrl: 'http://test',
    authorization: 'client',
    store: { get: () => state.session, set: (session) => { state.session = session } },
    transport: async (input) => {
      await new Promise(resolve => setTimeout(resolve, 5))
      return handler(input)
    },
  })
  return { state, request }
}

it('同时过期的请求只刷新一次', async () => {
  let refreshes = 0
  const { state, request } = setup((input) => {
    if (input.url.endsWith('/refresh')) {
      refreshes++
      expect(input.headers.Token).toBeUndefined()
      return ok({ token: 'new', refreshToken: 'refresh-2', tenantId: '7', expire: 1 })
    }
    return input.headers.Token === 'new' ? ok(input.url) : expired
  })
  expect(await Promise.all(['/a', '/b', '/c'].map(path => request('GET', path)))).toEqual(['http://test/a', 'http://test/b', 'http://test/c'])
  expect(refreshes).toBe(1)
  expect(state.session).toEqual({ token: 'new', refreshToken: 'refresh-2', tenantId: '7' })
})

it('刷新时断网不会退出登录', async () => {
  const { state, request } = setup((input) => {
    if (input.url.endsWith('/refresh')) throw new Error('offline')
    return expired
  })
  await expect(request('GET', '/a')).rejects.toMatchObject({ kind: 'offline' })
  expect(state.session).toBeDefined()
})

it('刷新时用户退出了，不能又变成已登录', async () => {
  const { state, request } = setup((input) => {
    if (!input.url.endsWith('/refresh')) return expired
    state.session = undefined
    return ok({ token: 'new', refreshToken: 'refresh-2', tenantId: '7' })
  })
  await expect(request('GET', '/a')).rejects.toMatchObject({ kind: 'signed-out' })
  expect(state.session).toBeUndefined()
})

it('客户端标识编码与标准一致', () => {
  for (const text of ['a:', 'id:secret', 'thinglinks_mobile:x', '']) expect(base64(text)).toBe(btoa(text))
})
