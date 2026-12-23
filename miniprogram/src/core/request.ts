import { createApiClient } from './api-client'
import { base64 } from './base64'
import { useSession } from './session'

const { VITE_BASE_URL, VITE_CLIENT_ID, VITE_CLIENT_SECRET } = import.meta.env

export const request = createApiClient({
  baseUrl: VITE_BASE_URL,
  authorization: base64(`${VITE_CLIENT_ID}:${VITE_CLIENT_SECRET}`),
  store: { get: () => useSession().session, set: session => useSession().set(session) },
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
