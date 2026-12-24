import type { ThingLinks } from '@/thinglinks'
import type { QueryClient } from '@tanstack/vue-query'
import { VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { createSSRApp, effectScope } from 'vue'
import { createQueryClient } from '@/app/query-client'
import { provideThingLinks } from '@/thinglinks'

/** 和 app/install.ts 一样装好各部分，业务接口换成假的。run 相当于在组件的 setup 里执行，stop 相当于离开页面 */
export function createTestApp(thinglinks: object = {}, queryClient: QueryClient = createQueryClient()) {
  const app = createSSRApp({ render: () => null }).use(createPinia()).use(VueQueryPlugin, { queryClient })
  provideThingLinks(app, thinglinks as ThingLinks)
  const scope = effectScope()
  return { app, queryClient, run: <T>(setup: () => T) => app.runWithContext(() => scope.run(setup)!), stop: () => scope.stop() }
}

/** 请求库要监听网络，页面以外的测试用不到 */
export const network = {
  onNetworkStatusChange: () => undefined,
  offNetworkStatusChange: () => undefined,
  getNetworkType: () => undefined,
}
