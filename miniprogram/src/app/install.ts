import type { App } from 'vue'
import { VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { ref } from 'vue'
import { t } from '@/core/i18n'
import { LARGE_TEXT } from '@/core/large-text'
import { useSession } from '@/core/session'
import { accessKey } from '@/features/access/queries'
import { useLanguage } from '@/platform/language'
import { isLargeText } from '@/platform/text-size'
import { provideThingLinks } from '@/thinglinks'
import { toast } from '@/ui/feedback'
import { createClient } from './client'
import { useMenuPages } from './menu-pages'
import { watchOpenTargets } from './open-coordinator'
import { createQueryClient } from './query-client'
import { watchSessionChange } from './session-change'
import { startup } from './startup'

/** 创建各部分并互相连上。依赖都从这里传进去，页面和组件用 useThingLinks、useSession 等取用 */
export function installApp(app: App) {
  startup.start()
  app.use(createPinia())
  // 要在取任何文案之前
  useLanguage()
  const session = useSession()
  session.limit(() => startup.consented.value)

  const queryClient = createQueryClient()
  app.use(VueQueryPlugin, { queryClient })
  provideThingLinks(app, createClient({ get: () => session.session, set: session.set }, {
    onForbidden: () => queryClient.invalidateQueries({ queryKey: accessKey }),
    onExpired: () => toast(t('auth.expired')),
  }))
  app.provide(LARGE_TEXT, ref(isLargeText()))

  app.runWithContext(() => {
    watchSessionChange()
    useMenuPages()
    watchOpenTargets()
  })
}
