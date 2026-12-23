import type { Session } from '@/core/api-client'
import { createApiClient } from '@/core/api-client'
import { base64 } from '@/core/base64'
import { useSession } from '@/core/session'
import { createThingLinks } from './thinglinks'

const { VITE_BASE_URL, VITE_CLIENT_ID, VITE_CLIENT_SECRET } = import.meta.env

const store = { get: () => useSession().session, set: (session: Session | undefined) => useSession().set(session) }

let forbiddenListener: (() => void) | undefined

/** 由 main.ts 在启动时登记 */
export const listenForbidden = (listener: () => void) => { forbiddenListener = listener }

const request = createApiClient({
  baseUrl: VITE_BASE_URL,
  authorization: base64(`${VITE_CLIENT_ID}:${VITE_CLIENT_SECRET}`),
  store,
  onForbidden: () => forbiddenListener?.(),
  transport: ({ url, method, headers, body }) => new Promise((resolve, reject) => {
    uni.request({
      url,
      method,
      header: headers,
      data: body as UniApp.RequestOptions['data'],
      timeout: 30_000,
      success: ({ statusCode, data }) => resolve({ status: statusCode, body: data }),
      fail: reject,
    })
  }),
})

/** 全部业务接口的唯一实例 */
export const thinglinks = createThingLinks({ request, store })
