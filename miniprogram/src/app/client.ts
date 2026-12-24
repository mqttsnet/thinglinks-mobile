import type { SessionStore } from '@/core/api-client'
import { appConfig } from '@/config'
import { createApiClient } from '@/core/api-client'
import { base64 } from '@/core/base64'
import { fileTransport, sendRequest } from '@/platform/http'
import { createThingLinks } from '@/thinglinks'

/** 还没有接入的能力在 createThingLinks 的第二个参数里传：确认通知、实时数据 */
export const createClient = (store: SessionStore, events: { onForbidden: () => void, onExpired: () => void }) => createThingLinks({
  store,
  request: createApiClient({
    baseUrl: appConfig.baseUrl,
    authorization: base64(`${appConfig.clientId}:${appConfig.clientSecret}`),
    store,
    // 断网刚恢复时常常马上就能成功
    retryDelays: [300, 1_000],
    transport: sendRequest,
    files: fileTransport,
    ...events,
  }),
})
