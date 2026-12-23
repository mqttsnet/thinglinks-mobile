import { ApiError } from '@/core/api-client'

/**
 * 空间接口特有的失败原因。和网关的“没有资源权限”不同，不需要重新获取权限。
 * - gone：空间不存在，或者我已经不是成员，回到空间列表并刷新
 * - role：空间身份不够，通常是刚被调整了角色，提示后刷新空间详情
 */
export type SpaceError = 'gone' | 'role'

const CODES: Record<number, SpaceError> = { 100300001: 'gone', 100300002: 'role' }

/** 不是空间特有的失败时返回 undefined，按普通错误处理 */
export const spaceErrorOf = (error: unknown): SpaceError | undefined =>
  error instanceof ApiError && error.code !== undefined ? CODES[error.code] : undefined
