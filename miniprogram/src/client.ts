import type { Session } from '@/core/api-client'
import { appConfig } from '@/config'
import { createApiClient } from '@/core/api-client'
import { base64 } from '@/core/base64'
import { createRealtimeChannel } from '@/core/realtime'
import { useSession } from '@/core/session'
import { fileTransport, sendRequest } from '@/platform/http'
import { createThingLinks } from './thinglinks'

const store = { get: () => useSession().session, set: (session: Session | undefined, expired?: boolean) => useSession().set(session, expired) }

/** 由 main.ts 在启动时登记 */
export const listeners: { forbidden?: () => void, expired?: () => void } = {}

const request = createApiClient({
  baseUrl: appConfig.baseUrl,
  authorization: base64(`${appConfig.clientId}:${appConfig.clientSecret}`),
  store,
  onForbidden: () => listeners.forbidden?.(),
  onExpired: () => listeners.expired?.(),
  // 断网刚恢复时常常马上就能成功
  retryDelays: [300, 1_000],
  transport: sendRequest,
  files: fileTransport,
})

/** 全部业务接口的唯一实例 */
export const thinglinks = createThingLinks({ request, store })

/** 实时数据。还没有选定用哪种连接，没有传 RealtimeTransport，页面用定时查询 */
export const realtime = createRealtimeChannel(store.get)
