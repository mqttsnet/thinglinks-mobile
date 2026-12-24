import type { Session } from '@/core/api-client'
import type { HttpReply } from '@/core/api-error'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import { AbortController } from '@/core/abort'
import { createApiClient } from '@/core/api-client'
import { RequestCancelled, RequestTimeout } from '@/core/api-error'
import { fileTransport, sendRequest } from '@/platform/http'

type Options = Record<string, unknown> & { success: (result: unknown) => void, fail: (error: unknown) => void }

/** 平台收到的请求。测试自己决定什么时候答复 */
let sent: Options[]
let progress: ((event: Record<string, number>) => void) | undefined
let gotHeaders: ((event: { header: Record<string, string> }) => void) | undefined
let fileText: string | undefined
const abort = vi.fn()
const task = (options: Options) => {
  sent.push(options)
  return { abort, onProgressUpdate: (listener: typeof progress) => { progress = listener }, onHeadersReceived: (listener: typeof gotHeaders) => { gotHeaders = listener } }
}
const uni = {
  request: task,
  uploadFile: task,
  downloadFile: task,
  getFileSystemManager: () => ({
    readFile: ({ success, fail }: { success: (result: { data: string }) => void, fail: () => void }) => fileText === undefined ? fail() : success({ data: fileText }),
  }),
}

beforeEach(() => {
  vi.clearAllMocks()
  vi.stubGlobal('uni', uni)
  sent = []
  fileText = undefined
})
afterEach(() => vi.useRealTimers())

function client(session: Session | undefined = { token: 'old', refreshToken: 'r', tenantId: '7' }) {
  const state = { session: session as Session | undefined }
  const store = { get: () => state.session, set: (next: Session | undefined) => { state.session = next } }
  return { state, request: createApiClient({ baseUrl: 'http://test', authorization: 'x', store, transport: sendRequest, files: fileTransport }) }
}
const reply = (code: number, data?: unknown): HttpReply['body'] => ({ code, data })
const next = () => new Promise(resolve => setTimeout(resolve))

it('取消时真正中止请求', async () => {
  const controller = new AbortController()
  const pending = sendRequest({ url: 'u', method: 'GET', headers: {}, signal: controller.signal })
  controller.abort()
  await expect(pending).rejects.toBeInstanceOf(RequestCancelled)
  expect(abort).toHaveBeenCalledOnce()
  // 平台随后的失败回调不再有影响
  sent[0]!.fail({ errMsg: 'request:fail abort' })
})

it('答复以后再取消不会中止', async () => {
  const controller = new AbortController()
  const pending = sendRequest({ url: 'u', method: 'GET', headers: {}, signal: controller.signal })
  sent[0]!.success({ statusCode: 200, data: { code: 0 } })
  expect(await pending).toEqual({ status: 200, body: { code: 0 } })
  controller.abort()
  expect(abort).not.toHaveBeenCalled()
})

it.each([
  [{ errMsg: 'request:fail timeout' }, true],
  [{ errMsg: 'request:fail 请求超时' }, true],
  [{ error: 13, errorMessage: '' }, true],
  [{ errMsg: 'request:fail url not in domain list' }, false],
])('认出各平台的超时：%j', async (error, isTimeout) => {
  const pending = sendRequest({ url: 'u', method: 'GET', headers: {} }).catch((reason: unknown) => reason)
  sent[0]!.fail(error)
  expect(await pending instanceof RequestTimeout).toBe(isTimeout)
})

it('上传：带登录态和进度，令牌过期时刷新后重新上传', async () => {
  const { request, state } = client()
  const onProgress = vi.fn()
  const pending = request.upload<string>('/file', '/tmp/a.mp4', { fields: { type: 'avatar' }, onProgress })
  await next()
  expect(sent[0]).toMatchObject({ url: 'http://test/file', filePath: '/tmp/a.mp4', name: 'file', fileType: 'video', formData: { type: 'avatar' }, header: { Token: 'old', TenantId: '7' } })
  progress!({ totalBytesSent: 5, totalBytesExpectedToSend: 10 })
  progress!({ totalBytesSent: 6, totalBytesExpectedToSend: 0 })
  expect(onProgress.mock.calls).toEqual([[5, 10], [6, undefined]])
  sent[0]!.success({ statusCode: 401, data: JSON.stringify(reply(40001)) })
  await next()
  sent[1]!.success({ statusCode: 200, data: reply(0, { token: 'new', refreshToken: 'r2', tenantId: '7' }) })
  await next()
  expect(sent[2]!.header).toMatchObject({ Token: 'new' })
  sent[2]!.success({ statusCode: '200', data: JSON.stringify(reply(0, 'id-1')) })
  expect(await pending).toBe('id-1')
  expect(state.session?.token).toBe('new')
})

it('上传失败的分类和普通请求一致，不自动再试', async () => {
  const { request } = client()
  const failure = async (answer: (options: Options) => void) => {
    const pending = request.upload('/file', 'a').then(() => undefined, (error: { kind: string }) => error.kind)
    await next()
    answer(sent[sent.length - 1]!)
    return pending
  }
  expect(await failure(({ success }) => success({ statusCode: 200, data: JSON.stringify(reply(-9)) }))).toBe('business')
  expect(await failure(({ success }) => success({ statusCode: 502, data: '<html>' }))).toBe('unavailable')
  expect(await failure(({ fail }) => fail({ errMsg: 'uploadFile:fail' }))).toBe('offline')
  expect(sent).toHaveLength(3)
})

it('下载：返回临时文件；服务端返回错误说明时不当成文件', async () => {
  const { request } = client()
  const download = async (answer: () => void) => {
    const pending = request.download('/file', { query: { id: '1' } }).catch((error: { kind: string }) => error.kind)
    await next()
    answer()
    return pending
  }
  const succeed = (statusCode?: number) => sent[sent.length - 1]!.success({ statusCode, tempFilePath: '/tmp/x' })
  expect(await download(() => succeed(200))).toBe('/tmp/x')
  expect(sent[0]).toMatchObject({ url: 'http://test/file?id=1', header: { Token: 'old' } })
  // 支付宝不返回状态码
  fileText = '{"name":"普通的 JSON 文件"}'
  expect(await download(() => succeed())).toBe('/tmp/x')
  fileText = JSON.stringify(reply(-9))
  expect(await download(() => succeed(200))).toBe('business')
  expect(await download(() => succeed(403))).toBe('forbidden')
  // 写明是附件的，内容再像错误说明也是文件
  expect(await download(() => {
    gotHeaders!({ header: { 'Content-Disposition': 'attachment' } })
    succeed(200)
  })).toBe('/tmp/x')
  fileText = '<html>'
  expect(await download(() => succeed(502))).toBe('unavailable')
})

it('下载可以取消；有进度以后 30 秒没有动静算超时', async () => {
  const { request } = client()
  const controller = new AbortController()
  const cancelled = request.download('/file', { signal: controller.signal })
  await next()
  controller.abort()
  await expect(cancelled).rejects.toBeInstanceOf(RequestCancelled)
  expect(abort).toHaveBeenCalledOnce()

  vi.useFakeTimers()
  const stalled = request.download('/file').catch((error: unknown) => error)
  await vi.advanceTimersByTimeAsync(60_000)
  progress!({ totalBytesWritten: 1, totalBytesExpectedToWrite: 10 })
  await vi.advanceTimersByTimeAsync(29_000)
  progress!({ totalBytesWritten: 2, totalBytesExpectedToWrite: 10 })
  await vi.advanceTimersByTimeAsync(30_000)
  expect(await stalled).toMatchObject({ kind: 'offline', timeout: true })
  expect(abort).toHaveBeenCalledTimes(2)
})
