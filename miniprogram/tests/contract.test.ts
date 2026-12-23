import type { ApiErrorKind, HttpReply, HttpRequest, Session } from '@/core/api-client'
import type { Property } from '@/features/panel/thing-model'
import { expect, it } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { connectStatusOf } from '@/core/connect-status'
import { createThingLinks } from '@/thinglinks'
import { controlOf } from '@/features/panel/thing-model'
import { canInSpace, SPACE_ACTIONS, spaceRoleOf } from '@/features/space/role'
import apiCases from '../../contracts/cases/api-client.json'
import statuses from '../../contracts/cases/connect-status.json'
import endpoints from '../../contracts/cases/endpoints.json'
import access from '../../contracts/cases/space-access.json'
import controls from '../../contracts/cases/thing-model.json'

it.each(controls)('物模型控件：$name', ({ property, control }) => expect(controlOf(property as Property)).toBe(control))
it.each(statuses)('连接状态：$value', ({ value, status }) => expect(connectStatusOf(value)).toBe(status))

interface ApiCase {
  name: string
  session?: Session
  request: { method: HttpRequest['method'], path: string }
  replies: HttpReply[]
  sent: { path: string, token?: string, tenantId?: string }[]
  data?: unknown
  error?: { kind: ApiErrorKind, code?: number, message?: string }
  sessionAfter?: Session
}

// 依次返回 replies，核对实际发出的请求和结果
it.each(apiCases as ApiCase[])('请求层：$name', async ({ session, request, replies, sent, data, error, sessionAfter }) => {
  const state = { session }
  const actual: ApiCase['sent'] = []
  const send = createApiClient({
    baseUrl: 'http://test',
    authorization: 'client',
    store: { get: () => state.session, set: (next) => { state.session = next } },
    transport: async ({ url, headers }) => {
      actual.push({ path: url.replace('http://test', ''), token: headers.Token, tenantId: headers.TenantId })
      return replies[actual.length - 1]!
    },
  })
  const result = send(request.method, request.path)
  if (error) await expect(result).rejects.toMatchObject(error)
  else expect(await result).toEqual(data)
  expect(actual).toEqual(sent)
  expect(state.session).toEqual(sessionAfter)
})

it.each(access)('空间角色：$role', ({ memberType, role, can }) => {
  expect(spaceRoleOf(memberType)).toBe(role)
  expect(SPACE_ACTIONS.filter(action => canInSpace(spaceRoleOf(memberType), action))).toEqual(can)
})

interface EndpointCase {
  call: string
  args: unknown[]
  method: string
  path: string
  query?: Record<string, string>
  body?: unknown
  data: unknown
  result?: unknown
  sessionAfter?: Session | null
}

it.each(endpoints as unknown as EndpointCase[])('接口：$call $args', async ({ call, args, method, path, query = {}, body, data, result, sessionAfter }) => {
  const signedIn: Session = { token: 'old', refreshToken: 'refresh-1', tenantId: '7' }
  const state: { session?: Session } = { session: signedIn }
  const sent: unknown[] = []
  const store = { get: () => state.session, set: (next: Session | undefined) => { state.session = next } }
  const request = createApiClient({
    baseUrl: 'http://test',
    authorization: 'client',
    store,
    transport: async (input) => {
      const url = new URL(input.url)
      const actualQuery: Record<string, string> = {}
      url.searchParams.forEach((value, key) => { actualQuery[key] = value })
      sent.push({ method: input.method, path: url.pathname, query: actualQuery, body: input.body })
      return { status: 200, body: { code: 0, data } }
    },
  })
  const [group, name] = call.split('.') as [string, string]
  const service = createThingLinks({ request, store }) as unknown as Record<string, Record<string, (...args: unknown[]) => Promise<unknown>>>
  const actual = await service[group]![name]!(...args)
  expect(sent).toEqual([{ method, path, query, body }])
  if (result !== undefined) expect(actual).toMatchObject(result as object)
  expect(state.session).toEqual(sessionAfter === undefined ? signedIn : sessionAfter ?? undefined)
})
