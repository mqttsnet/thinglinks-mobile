import { focusManager, QueryClient, VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { createSSRApp } from 'vue'
import { listeners } from '@/client'
import { ApiError } from '@/core/api-client'
import { t } from '@/core/i18n'
import { ACCESS_KEY } from '@/features/access/queries'
import { watchSessionChange } from '@/session-change'
import { toast, toastError } from '@/ui/feedback'
import App from './App.vue'
import '@/design/generated/tokens.css'
import '@/design/generated/illustrations.css'
import '@/design/generated/logo.css'
import 'virtual:uno.css'

/** 服务端已经明确答复的错误，再试一次结果也一样 */
const isTemporary = (error: unknown) => error instanceof ApiError && (error.kind === 'offline' || error.kind === 'unavailable')

export function createApp() {
  const app = createSSRApp(App)
  // 小程序没有浏览器的可见性事件，由 App.vue 的 onShow / onHide 通知
  focusManager.setEventListener(() => undefined)
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: (count, error) => count < 1 && isTemporary(error), staleTime: 5_000, networkMode: 'always' },
      mutations: { networkMode: 'always', onError: toastError },
    },
  })
  listeners.forbidden = () => queryClient.invalidateQueries({ queryKey: [ACCESS_KEY] })
  listeners.expired = () => toast(t('auth.expired'))
  const pinia = createPinia()
  app.use(pinia).use(VueQueryPlugin, { queryClient })

  watchSessionChange(pinia, queryClient)

  return { app }
}
