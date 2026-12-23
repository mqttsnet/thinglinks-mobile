import { environmentManager, focusManager, QueryClient } from '@tanstack/vue-query'
import { ApiError } from '@/core/api-client'
import { toastError } from '@/ui/feedback'

/** 服务端已经明确答复的错误，再试一次结果也一样 */
const isTemporary = (error: unknown) => error instanceof ApiError && (error.kind === 'offline' || error.kind === 'unavailable')

export function createQueryClient() {
  // 小程序没有 window，请求库会当成服务端：不监听前后台切换，回到前台也不刷新
  environmentManager.setIsServer(() => false)
  // 小程序没有浏览器的可见性事件，由 App.vue 的 onShow / onHide 通知。先给初始值，避免它去读 document
  focusManager.setEventListener(() => undefined)
  focusManager.setFocused(true)
  return new QueryClient({
    defaultOptions: {
      queries: { retry: (count, error) => count < 1 && isTemporary(error), staleTime: 5_000, networkMode: 'always' },
      mutations: { networkMode: 'always', onError: toastError },
    },
  })
}
