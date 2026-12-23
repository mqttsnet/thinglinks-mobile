import type { SpaceInvitation } from './service'

/** 从邀请二维码里读出的内容。规则由 contracts/cases/invitation-codes.json 约束 */
export interface SpaceInvitationCode { tenantId: string, token: string }

const SCENE = 'spaceInvitation'

/** 二维码的内容，由 parseInvitationCode 解析 */
export const qrContentOf = ({ scene, tenantId, token }: SpaceInvitation) => JSON.stringify({ scene, tenantId, token })

/** 不是空间邀请时返回 undefined */
export function parseInvitationCode(text: string): SpaceInvitationCode | undefined {
  let content: unknown
  try {
    content = JSON.parse(text)
  }
  catch {
    return undefined
  }
  if (typeof content !== 'object' || content === null || Array.isArray(content)) return undefined
  const field = (name: string) => {
    const value = (content as Record<string, unknown>)[name]
    return typeof value === 'string' || typeof value === 'number' ? `${value}`.trim() : ''
  }
  const code = { tenantId: field('tenantId'), token: field('token') }
  return field('scene') === SCENE && code.tenantId && code.token ? code : undefined
}
