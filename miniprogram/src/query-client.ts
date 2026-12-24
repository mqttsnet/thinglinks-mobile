import { environmentManager, focusManager, onlineManager, QueryClient } from '@tanstack/vue-query'
import { watchNetwork } from '@/platform/network'
import { toastError } from '@/ui/feedback'

export function createQueryClient() {
  // 小程序没有 window，请求库会当成服务端：不监听前后台切换，回到前台也不刷新
  environmentManager.setIsServer(() => false)
  // 小程序没有浏览器的可见性事件，由 App.vue 的 onShow / onHide 通知。先给初始值，避免它去读 document
  focusManager.setEventListener(() => undefined)
  focusManager.setFocused(true)
  onlineManager.setEventListener(watchNetwork)
  return new QueryClient({
    defaultOptions: {
      // 请求层已经会自动再试，这里再试次数会相乘。networkMode 是 always 时默认不在恢复网络后刷新，所以写明
      queries: { retry: false, staleTime: 5_000, networkMode: 'always', refetchOnReconnect: true },
      mutations: { networkMode: 'always', onError: toastError },
    },
  })
}
