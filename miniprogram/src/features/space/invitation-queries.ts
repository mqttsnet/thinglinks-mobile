import type { SpaceId } from './queries'
import { queryOptions } from '@tanstack/vue-query'
import { toValue } from 'vue'
import { useScopedQuery } from '@/scoped-query'
import { busy } from '@/ui/feedback'
import { inSpace, spaceKeys, useSpaceMutation } from './queries'

/** 还没使用的邀请，只有能管理成员的人可以看 */
export const useInvitations = (id: SpaceId, enabled: () => boolean) =>
  useScopedQuery(scope => inSpace(spaceKeys.invitations, scope, toValue(id), (spaces, id, signal) => spaces.invitations(id, signal)), { enabled })

export const useInvite = () => useSpaceMutation((spaces, { id, admin, minutes }: { id: string, admin: boolean, minutes: number }) =>
  spaces.invite(id, admin, minutes), { refreshes: [spaceKeys.invitations] })

export const useRevokeInvitation = () => useSpaceMutation((spaces, { id, invitationId }: { id: string, invitationId: string }) =>
  busy(spaces.revokeInvitation(id, invitationId)), { refreshes: [spaceKeys.invitations] })

/** 加入前给用户确认的内容。离开页面就不留，邀请码不在缓存里存着 */
export const useInvitationPreview = (token: string | undefined) => useScopedQuery(({ thinglinks, user }) => queryOptions({
  queryKey: ['space', 'invitation-preview', user, token],
  queryFn: ({ signal }) => thinglinks.spaces.previewInvitation(token!, signal),
  enabled: !!user.tenantId && !!token,
  gcTime: 0,
}))

/** 返回空间编号 */
export const useAcceptInvitation = () => useSpaceMutation((spaces, token: string) => spaces.acceptInvitation(token), { refreshes: [spaceKeys.list, spaceKeys.detail] })
