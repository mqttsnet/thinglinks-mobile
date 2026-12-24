import type { MaybeRefOrGetter } from 'vue'
import { useQuery } from '@tanstack/vue-query'
import { toValue } from 'vue'
import { thinglinks } from '@/client'
import { useQueryScope } from '@/core/query-scope'
import { busy } from '@/ui/feedback'
import { INVITATIONS, SPACE, SPACES, useSpaceMutation, useSpaceQuery } from './queries'

/** 还没使用的邀请，只有能管理成员的人可以看 */
export const useInvitations = (id: MaybeRefOrGetter<string | undefined>, enabled: () => boolean) =>
  useSpaceQuery(INVITATIONS, id, thinglinks.spaces.invitations, { enabled })

export const useInvite = () => useSpaceMutation(({ id, admin, minutes }: { id: string, admin: boolean, minutes: number }) => thinglinks.spaces.invite(id, admin, minutes), [INVITATIONS])

export const useRevokeInvitation = () => useSpaceMutation(({ id, invitationId }: { id: string, invitationId: string }) => busy(thinglinks.spaces.revokeInvitation(id, invitationId)), [INVITATIONS])

/** 加入前给用户确认的内容。离开页面就不留，邀请码不在缓存里存着 */
export function useInvitationPreview(token: MaybeRefOrGetter<string | undefined>) {
  const scope = useQueryScope()
  return useQuery({
    queryKey: ['invitation-preview', scope, () => toValue(token)],
    queryFn: ({ signal }) => thinglinks.spaces.previewInvitation(toValue(token)!, signal),
    enabled: () => !!scope.value.tenantId && !!toValue(token),
    gcTime: 0,
  })
}

/** 返回空间编号 */
export const useAcceptInvitation = () => useSpaceMutation((token: string) => thinglinks.spaces.acceptInvitation(token), [SPACES, SPACE])
