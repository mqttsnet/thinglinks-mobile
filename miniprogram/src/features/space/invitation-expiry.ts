/** 刚生成的邀请到了所选时长就算失效。服务端时间和本机可能不一致，所以用生成时的本机时间算，不解析服务端返回的时间 */
export const isInvitationExpired = (createdAt: number, minutes: number, now: number) => now - createdAt >= minutes * 60_000
