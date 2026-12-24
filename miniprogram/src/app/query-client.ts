import { environmentManager, focusManager, MutationCache, onlineManager, QueryCache, QueryClient } from '@tanstack/vue-query'
import { leaveIfGone } from '@/features/space/queries'
import { watchNetwork } from '@/platform/network'
import { toastError } from '@/ui/feedback'

/** 查询库的设置，和所有请求失败时统一的处理。meta 的含义见 scoped-query.ts */
export function createQueryClient() {
  // 小程序没有 window，请求库会当成服务端：不监听前后台切换，回到前台也不刷新
  environmentManager.setIsServer(() => false)
  // 小程序没有浏览器的可见性事件，由 app/lifecycle.ts 通知。先给初始值，避免它去读 document
  focusManager.setEventListener(() => undefined)
  focusManager.setFocused(true)
  onlineManager.setEventListener(watchNetwork)

  const client: QueryClient = new QueryClient({
    defaultOptions: {
      // 请求层已经会自动再试，这里再试次数会相乘。networkMode 是 always 时默认不在恢复网络后刷新，所以写明
      queries: { retry: false, staleTime: 5_000, networkMode: 'always', refetchOnReconnect: true },
      mutations: { networkMode: 'always' },
    },
    queryCache: new QueryCache({
      // 其他错误由页面显示。没有页面在看的不用处理
      onError(error, { observers }) {
        if (observers.length) leaveIfGone(client, error, observers.every(({ options }) => options.meta?.background))
      },
    }),
    mutationCache: new MutationCache({
      onSuccess(_data, _input, _result, { meta }) {
        const refreshed = Promise.all((meta?.refreshes ?? []).map(queryKey => client.invalidateQueries({ queryKey })))
        return meta?.awaitsRefresh ? refreshed : undefined
      },
      async onError(error, _input, _result, { meta }) {
        if (!meta?.silent && !await leaveIfGone(client, error)) toastError(error)
      },
    }),
  })
  return client
}
