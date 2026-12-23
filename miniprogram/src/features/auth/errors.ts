import { ApiError } from '@/core/api-client'

/**
 * 登录接口特有的失败原因，见 docs/app-login-api.md
 * - wrong-code：验证码错误，留在本页重新输入
 * - not-enabled：微信登录没有启用，隐藏按钮
 * - ticket-expired：绑定手机号的票据过期，重新授权
 */
export type AuthError = 'wrong-code' | 'not-enabled' | 'ticket-expired'

const CODES: Record<number, AuthError> = { [-9]: 'wrong-code', [-12]: 'wrong-code', 100200004: 'not-enabled', 100200006: 'ticket-expired' }

/** 不是登录特有的失败时返回 undefined，按普通错误处理 */
export const authErrorOf = (error: unknown): AuthError | undefined =>
  error instanceof ApiError && error.code !== undefined ? CODES[error.code] : undefined
