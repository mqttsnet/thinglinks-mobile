import { environmentOf } from '@/core/environment'

const env = import.meta.env

/** 打包时写入的配置，运行中不能修改。各环境的值见 env/ */
export const appConfig = {
  environment: environmentOf(env.VITE_ENV),
  version: env.VITE_APP_VERSION,
  baseUrl: env.VITE_BASE_URL,
  clientId: env.VITE_CLIENT_ID,
  clientSecret: env.VITE_CLIENT_SECRET,
  /** 没有配置时是空字符串 */
  agreements: { terms: env.VITE_TERMS_URL, privacy: env.VITE_PRIVACY_URL },
  policyVersion: env.VITE_POLICY_VERSION || '1',
}
