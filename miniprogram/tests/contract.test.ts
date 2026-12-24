import type { HttpRequest, Session } from '@/core/api-client'
import type { ApiErrorKind, HttpReply } from '@/core/api-error'
import type { Property } from '@/features/panel/thing-model'
import { expect, it } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { ApiError } from '@/core/api-error'
import { connectStatusOf } from '@/core/connect-status'
import { createAccess, SPACE_ACTIONS } from '@/features/access/access'
import { authErrorOf } from '@/features/auth/errors'
import { controlOf } from '@/features/panel/thing-model'
import { spaceErrorOf } from '@/features/space/errors'
import { parseInvitationCode, qrContentOf } from '@/features/space/invitation-code'
import { spaceRoleOf } from '@/features/space/role'
import { tenantEntryOf } from '@/features/tenant/service'
import { createThingLinks } from '@/thinglinks'
import resources from '../../contracts/app-resources.json'
import apiCases from '../../contracts/cases/api-client.json'
import authErrors from '../../contracts/cases/auth-errors.json'
import statuses from '../../contracts/cases/connect-status.json'
import endpoints from '../../contracts/cases/endpoints.json'
import invitationCodes from '../../contracts/cases/invitation-codes.json'
import memberAccess from '../../contracts/cases/member-access.json'
import access from '../../contracts/cases/space-access.json'
import spaceErrors from '../../contracts/cases/space-errors.json'
import tenantEntries from '../../contracts/cases/tenant-entry.json'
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

it.each(access)('空间权限：$name', ({ memberType, role, resources: codes, permissions }) => {
  const actual = createAccess(Array.isArray(codes) ? codes : resources.resources.map(item => item.code))
  expect(spaceRoleOf(memberType)).toBe(role)
  expect(Object.fromEntries(SPACE_ACTIONS.map(action => [action, actual.check(action, spaceRoleOf(memberType))]))).toEqual(permissions)
  expect(actual.isEmpty).toBe(Array.isArray(codes) && !codes.length)
})

it.each(authErrors)('登录错误：$name', ({ code, error }) =>
  expect(authErrorOf(new ApiError('business', '', code)) ?? null).toBe(error))

it.each(memberAccess)('成员操作：$name', ({ mine, target, ...permissions }) => {
  const all = createAccess(resources.resources.map(item => item.code))
  const check = (action: 'assign-admin' | 'manage-members') => all.checkMember(action, spaceRoleOf(mine), spaceRoleOf(target))
  expect({ 'assign-admin': check('assign-admin'), 'manage-members': check('manage-members') }).toEqual({ 'assign-admin': permissions['assign-admin'], 'manage-members': permissions['manage-members'] })
})

it.each(spaceErrors)('空间错误：$name', ({ code, error }) =>
  expect(spaceErrorOf(new ApiError('business', '', code ?? undefined)) ?? null).toBe(error))

it.each(invitationCodes)('邀请二维码：$name', ({ text, code }) => expect(parseInvitationCode(text) ?? null).toEqual(code))

it('生成的邀请二维码能被识别', () =>
  expect(parseInvitationCode(qrContentOf({ id: '31', scene: 'spaceInvitation', tenantId: '7', token: 't-1', expireTime: '' }))).toEqual({ tenantId: '7', token: 't-1' }))

it.each(tenantEntries)('进入企业：$name', ({ id, current, mine, joinable, step, tenantName }) =>
  expect(tenantEntryOf(id, current, mine, joinable)).toEqual({ id, step, name: tenantName ?? undefined }))

it('用到的业务接口都登记了资源', () => {
  const registered = resources.resources.flatMap(item => item.apis.map(({ method, path }) => ({ method, pattern: new RegExp(`^${path.replace(/\{\w+\}/g, '[^/]+')}$`) })))
  const missing = endpoints.filter(({ path }) => path.startsWith('/mobile/') && !path.includes('/anyone/'))
    .filter(({ method, path }) => !registered.some(item => item.method === method && item.pattern.test(path)))
  expect(missing.map(({ method, path }) => `${method} ${path}`)).toEqual([])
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
  if (typeof result === 'object') expect(actual).toMatchObject(result as object)
  else if (result !== undefined) expect(actual).toBe(result)
  expect(state.session).toEqual(sessionAfter === undefined ? signedIn : sessionAfter ?? undefined)
})
