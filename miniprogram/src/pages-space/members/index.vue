<script setup lang="ts">
import type { MemberAction, MemberRow } from '@/features/space/members'
import { computed } from 'vue'
import { t } from '@/core/i18n'
import InvitationList from '@/features/space/components/invitation-list.vue'
import MemberList from '@/features/space/components/member-list.vue'
import RoleGuide from '@/features/space/components/role-guide.vue'
import { useInvitations, useRevokeInvitation } from '@/features/space/invitation-queries'
import { memberRowsOf } from '@/features/space/members'
import { guarded } from '@/features/space/permission'
import { useRemoveMember, useSetAdmin } from '@/features/space/queries'
import { useSpacePage } from '@/features/space/space-page'
import { useMe } from '@/features/user/queries'
import { navigate, usePageTitle } from '@/navigation'
import { confirm, toast } from '@/ui/feedback'
import { loadStateOf, useLoadState } from '@/ui/load-state'

usePageTitle(() => t('space.detail.members'))

const { id, space, access, check, guard, state: spaceState } = useSpacePage()
// 不知道哪一位是我，就不能决定能对谁做什么
const meQuery = useMe()
const { mutate: setAdmin } = useSetAdmin()
const { mutate: removeMember } = useRemoveMember()
const { mutate: revoke } = useRevokeInvitation()

const state = useLoadState(spaceState, meQuery)
const members = computed(() => space.value && access.value ? memberRowsOf(space.value, access.value, meQuery.data.value?.id) : [])
const invite = guard('manage-members', () => navigate('space/invite', { id: id.value }))
const canManage = computed(() => check('manage-members') === 'granted')
const invitationsQuery = useInvitations(id, () => canManage.value)
const invitations = invitationsQuery.data
/** 还在加载时不占位置，失败了才显示 */
const invitationsState = computed(() => invitationsQuery.error.value ? loadStateOf(invitationsQuery) : undefined)

const onAction = (member: MemberRow, { type, permission }: MemberAction) => guarded(permission, async () => {
  if (type !== 'remove') setAdmin({ id: id.value, userId: member.id, admin: type === 'set-admin' })
  else if (await confirm(t('space.member.remove.confirm', member.name), { danger: true })) removeMember({ id: id.value, userId: member.id })
}).press()

async function revokeInvitation(invitationId: string) {
  if (await confirm(t('space.invite.revoke.confirm'), { danger: true })) revoke({ id: id.value, invitationId }, { onSuccess: () => toast(t('space.invite.revoked')) })
}
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else>
      <member-list :members="members" @action="onAction" />

      <view v-if="canManage && (invitationsState || invitations?.length)">
        <section-title :title="t('space.member.invitations')" />
        <tl-card v-if="invitationsState">
          <load-state-view :state="invitationsState" />
        </tl-card>
        <invitation-list v-else :invitations="invitations ?? []" @revoke="revokeInvitation" />
      </view>

      <view>
        <section-title :title="t('space.member.roles')" />
        <role-guide />
      </view>

      <view v-if="invite.visible" class="mt-3">
        <tl-button :text="t('space.invite.title')" @press="invite.press" />
      </view>
    </template>
  </view>
</template>
