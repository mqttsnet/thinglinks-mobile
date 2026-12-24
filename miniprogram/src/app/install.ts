import type { App } from 'vue'
import { VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { ref } from 'vue'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { TEXT_SCALE } from '@/core/text-scale'
import { accessKey } from '@/features/access/queries'
import { useLanguage } from '@/platform/language'
import { textScale } from '@/platform/text-size'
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
  const scale = ref(textScale())
  app.provide(TEXT_SCALE, scale)
  // 用户可能刚去改了字号
  uni.onAppShow(() => { scale.value = textScale() })

  app.runWithContext(() => {
    watchSessionChange()
    useMenuPages()
    watchOpenTargets()
  })
}
