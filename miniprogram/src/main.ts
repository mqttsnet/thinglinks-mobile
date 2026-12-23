import { focusManager, QueryClient, VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { createSSRApp } from 'vue'
import { listenForbidden } from '@/client'
import { ACCESS_KEY } from '@/features/access/queries'
import App from './App.vue'
import '@/design/generated/tokens.css'
import 'virtual:uno.css'

export function createApp() {
  const app = createSSRApp(App)
  // 小程序没有浏览器的可见性事件，由 App.vue 的 onShow / onHide 通知
  focusManager.setEventListener(() => undefined)
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: 1, staleTime: 5_000, networkMode: 'always' } } })
  listenForbidden(() => queryClient.invalidateQueries({ queryKey: [ACCESS_KEY] }))
  app.use(createPinia()).use(VueQueryPlugin, { queryClient })
  return { app }
}
