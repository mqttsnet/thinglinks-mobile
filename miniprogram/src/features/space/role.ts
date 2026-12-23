/** 我在空间里的角色。服务端以后新增取值时落到 unknown，只能查看。 */
export type SpaceRole = 'unknown' | 'member' | 'admin' | 'owner'

export const spaceRoleOf = (value: number | null | undefined): SpaceRole => (['member', 'admin', 'owner'] as const)[value ?? -1] ?? 'unknown'

/** 角色标签用哪种颜色 */
export const roleToneOf = (role: SpaceRole) => role === 'owner' ? 'brand' : role === 'admin' ? 'ok' : 'neutral'
