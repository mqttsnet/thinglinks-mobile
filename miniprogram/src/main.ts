import { VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { createSSRApp, ref } from 'vue'
import { listeners } from '@/client'
import { t } from '@/core/i18n'
import { LARGE_TEXT } from '@/core/large-text'
import { limitSession } from '@/core/session'
import { ACCESS_KEY } from '@/features/access/queries'
import { watchOpenTargets } from '@/open-coordinator'
import { isLargeText } from '@/platform/text-size'
import { createQueryClient } from '@/query-client'
import { watchSessionChange } from '@/session-change'
import { startup } from '@/startup'
import { toast } from '@/ui/feedback'
import App from './App.vue'
import '@/design/generated/tokens.css'
import '@/design/generated/illustrations.css'
import '@/design/generated/logo.css'
import 'virtual:uno.css'

export function createApp() {
  startup.start()
  limitSession(() => startup.consented.value)
  const app = createSSRApp(App)
  const queryClient = createQueryClient()
  listeners.forbidden = () => queryClient.invalidateQueries({ queryKey: [ACCESS_KEY] })
  listeners.expired = () => toast(t('auth.expired'))
  const pinia = createPinia()
  app.use(pinia).use(VueQueryPlugin, { queryClient }).provide(LARGE_TEXT, ref(isLargeText()))

  watchOpenTargets(pinia, queryClient, watchSessionChange(pinia, queryClient))

  return { app }
}
