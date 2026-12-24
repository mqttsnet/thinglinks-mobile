import { QueryClient, VueQueryPlugin } from '@tanstack/vue-query'
import { beforeEach, expect, it, vi } from 'vitest'
import { createApp, effectScope } from 'vue'
import { ApiError } from '@/core/api-client'
import { useBindMobile, useWechatSignIn } from '@/features/auth/wechat'

const auth = vi.hoisted(() => ({ wechatApp: vi.fn(), signInWithWechat: vi.fn(), bindWechat: vi.fn() }))
vi.mock('@/client', () => ({ thinglinks: { auth } }))
const requestLoginCode = vi.hoisted(() => vi.fn())
vi.mock('@/platform/login', () => ({ loginProvider: () => 'weixin', requestLoginCode }))

const uni = { navigateTo: vi.fn(), navigateBack: vi.fn(), showToast: vi.fn() }
vi.stubGlobal('uni', uni)

function run<T>(setup: () => T) {
  const app = createApp({}).use(VueQueryPlugin, { queryClient: new QueryClient() })
  return app.runWithContext(() => effectScope().run(setup)!)
}

beforeEach(() => {
  vi.clearAllMocks()
  requestLoginCode.mockResolvedValue('auth-code')
})

async function reachBinding() {
  auth.wechatApp.mockResolvedValue('app')
  auth.signInWithWechat.mockResolvedValue({ bindTicket: 'ticket' })
  const { appId, signIn } = run(useWechatSignIn)
  await vi.waitFor(() => expect(appId.value).toBe('app'))
  signIn()
  await vi.waitFor(() => expect(uni.navigateTo).toHaveBeenCalledWith({ url: '/pages-account/bind-mobile/index' }))
}

it('第一次用微信登录时带着票据进入绑定页', async () => {
  await reachBinding()
  expect(auth.signInWithWechat).toHaveBeenCalledWith('app', 'auth-code')

  auth.bindWechat.mockResolvedValue(undefined)
  await run(useBindMobile).mutateAsync('phone-code')
  expect(auth.bindWechat).toHaveBeenCalledWith('ticket', 'phone-code')
  expect(uni.navigateBack).not.toHaveBeenCalled()
})

it('票据过期时回到登录页，其他错误留在原页', async () => {
  auth.bindWechat.mockRejectedValue(new ApiError('business', '票据已过期', 100200006))
  await run(useBindMobile).mutateAsync('phone-code').catch(() => undefined)
  expect(uni.navigateBack).toHaveBeenCalledOnce()
  expect(uni.showToast).toHaveBeenCalledWith(expect.objectContaining({ title: '票据已过期' }))

  auth.bindWechat.mockRejectedValue(new ApiError('business', '不是大陆手机号', 100200005))
  await run(useBindMobile).mutateAsync('phone-code').catch(() => undefined)
  expect(uni.navigateBack).toHaveBeenCalledOnce()
})

it('后台没有启用时不显示微信登录', async () => {
  auth.wechatApp.mockResolvedValue(undefined)
  const { appId } = run(useWechatSignIn)
  await vi.waitFor(() => expect(appId.value).toBeNull())
})

it('没有取得授权时不登录：取消不提示，失败时提示', async () => {
  auth.wechatApp.mockResolvedValue('app')
  const { appId, signIn, signingIn } = run(useWechatSignIn)
  await vi.waitFor(() => expect(appId.value).toBe('app'))
  for (const errMsg of ['login:fail cancel', 'login:fail']) {
    requestLoginCode.mockRejectedValueOnce({ errMsg })
    signIn()
    await vi.waitFor(() => expect(signingIn.value).toBe(true))
    await vi.waitFor(() => expect(signingIn.value).toBe(false))
  }
  expect(uni.showToast.mock.calls).toEqual([[expect.objectContaining({ title: '操作没有完成，请重试' })]])
  expect([auth.signInWithWechat.mock.calls.length, uni.navigateTo.mock.calls.length]).toEqual([0, 0])
})
