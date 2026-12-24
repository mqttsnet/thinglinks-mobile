<script setup lang="ts">
import type { MemberAction, MemberRow } from '@/features/space/members'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import InvitationList from '@/features/space/components/invitation-list.vue'
import MemberList from '@/features/space/components/member-list.vue'
import RoleGuide from '@/features/space/components/role-guide.vue'
import { useInvitations, useRevokeInvitation } from '@/features/space/invitation-queries'
import { memberRowsOf } from '@/features/space/members'
import { openSpacePage } from '@/features/space/navigation'
import { whenGranted } from '@/features/space/permission'
import { useRemoveMember, useSetAdmin } from '@/features/space/queries'
import { useSpacePage } from '@/features/space/space-page'
import { useMe } from '@/features/user/queries'
import { confirm, toast } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '成员' } })

const { id, space, access, check, state: spaceState } = useSpacePage()
// 不知道哪一位是我，就不能决定能对谁做什么
const { data: me, error: meError, refetch: refetchMe } = useMe()
const { mutate: setAdmin } = useSetAdmin()
const { mutate: removeMember } = useRemoveMember()
const { mutate: revoke } = useRevokeInvitation()

const state = computed(() => spaceState.value ?? loadStateOf({ data: me.value, error: meError.value, retry: refetchMe }))
const members = computed(() => space.value && access.value ? memberRowsOf(space.value, access.value, me.value?.id) : [])
const manage = computed(() => check('manage-members'))
const { data: invitations, error: invitationsError, refetch: refetchInvitations } = useInvitations(id, () => manage.value === 'granted')
const invitationsState = computed(() => invitationsError.value ? loadStateOf({ data: invitations.value, error: invitationsError.value, retry: refetchInvitations }) : undefined)

const onAction = (member: MemberRow, { type, permission }: MemberAction) => whenGranted(permission, async () => {
  if (type !== 'remove') setAdmin({ id: id.value, userId: member.id, admin: type === 'set-admin' })
  else if (await confirm(t('space.member.remove.confirm', member.name), { danger: true })) removeMember({ id: id.value, userId: member.id })
})

async function revokeInvitation(invitationId: string) {
  if (await confirm(t('space.invite.revoke.confirm'), { danger: true })) revoke({ id: id.value, invitationId }, { onSuccess: () => toast(t('space.invite.revoked')) })
}
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else>
      <member-list :members="members" @action="onAction" />

      <view v-if="manage === 'granted' && (invitationsState || invitations?.length)">
        <section-title :title="t('space.member.invitations')" />
        <tl-card v-if="invitationsState">
          <tl-state-view :kind="invitationsState.kind" :message="invitationsState.message" :action="invitationsState.action" @action="invitationsState.run?.()" />
        </tl-card>
        <invitation-list v-else :invitations="invitations ?? []" @revoke="revokeInvitation" />
      </view>

      <view>
        <section-title :title="t('space.member.roles')" />
        <role-guide />
      </view>

      <view v-if="manage !== 'hidden'" class="mt-3">
        <tl-button :text="t('space.invite.title')" @press="whenGranted(manage, () => openSpacePage('invite', { id }))" />
      </view>
    </template>
  </view>
</template>
