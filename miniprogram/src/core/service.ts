import type { ApiClient, Session, SessionStore } from './api-client'

/** 各业务接口的依赖。测试时换成假的请求函数和登录态 */
export interface ServiceContext { request: ApiClient, store: SessionStore }

/** 只保留需要的字段，服务端多返回的内容不写进本机 */
export const sessionOf = ({ token, refreshToken, tenantId }: Session): Session => ({ token, refreshToken, tenantId: tenantId ?? undefined })
