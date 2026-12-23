import type { ApiErrorKind, HttpReply, HttpRequest, Session } from '@/core/api-client'
import type { Property } from '@/features/panel/thing-model'
import { expect, it } from 'vitest'
import { createApiClient } from '@/core/api-client'
import { connectStatusOf } from '@/core/connect-status'
import { controlOf } from '@/features/panel/thing-model'
import apiCases from '../../contracts/cases/api-client.json'
import statuses from '../../contracts/cases/connect-status.json'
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
