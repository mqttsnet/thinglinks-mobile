<script setup lang="ts">
import type { SpaceInvitation } from '@/features/space/service'
import { computed, ref } from 'vue'
import { t } from '@/core/i18n'
import InvitationCard from '@/features/space/components/invitation-card.vue'
import { useInvite, useRevokeInvitation } from '@/features/space/invitation-queries'
import { whenGranted } from '@/features/space/permission'
import { useSpacePage } from '@/features/space/space-page'
import { confirm, toast } from '@/ui/feedback'

definePage({ style: { navigationBarTitleText: '邀请成员' } })

const { id, space, check, state } = useSpacePage('manage-members')
const { mutate: invite, isPending } = useInvite()
const { mutate: revoke } = useRevokeInvitation()

const role = ref<'member' | 'admin'>('member')
const minutes = ref(30)
const expires = [
  { value: 30, text: t('space.invite.expire.minutes30') },
  { value: 120, text: t('space.invite.expire.hours2') },
  { value: 1440, text: t('space.invite.expire.hours24') },
]
const roles = computed(() => {
  const admin = check('assign-admin')
  return [
    { value: 'member', text: t('space.role.member') },
    ...(admin === 'hidden' ? [] : [{ value: 'admin', text: t('space.role.admin') }]),
  ]
})

/** 不能任命管理员的，点了说明原因，不改变选择 */
function chooseRole(value: string | number) {
  if (value === 'admin') whenGranted(check('assign-admin'), () => { role.value = 'admin' })
  else role.value = 'member'
}

/** 生成以后显示二维码，不再显示选项，免得和二维码对不上 */
const created = ref<{ invitation: SpaceInvitation, role: 'member' | 'admin', minutes: number, createdAt: number }>()

function create() {
  // 从发出请求时算起，网络慢时宁可早一点失效
  const options = { role: role.value, minutes: minutes.value, createdAt: Date.now() }
  invite({ id: id.value, admin: options.role === 'admin', minutes: options.minutes }, { onSuccess: (invitation) => { created.value = { ...options, invitation } } })
}

async function revokeCreated() {
  if (!created.value || !await confirm(t('space.invite.revoke.confirm'), { danger: true })) return
  revoke({ id: id.value, invitationId: created.value.invitation.id }, {
    onSuccess() {
      created.value = undefined
      toast(t('space.invite.revoked'))
    },
  })
}
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <invitation-card
      v-else-if="created && space"
      :invitation="created.invitation"
      :space="space.spaceName"
      :role="t(`space.role.${created.role}`)"
      :created-at="created.createdAt"
      :minutes="created.minutes"
      :regenerating="isPending"
      @again="create"
      @revoke="revokeCreated"
    />
    <template v-else>
      <view>
        <view class="pb-2 text-sm text-secondary" aria-hidden="true">{{ t('space.invite.role') }}</view>
        <tl-segmented :model-value="role" :label="t('space.invite.role')" :options="roles" @update:model-value="chooseRole" />
      </view>
      <view>
        <view class="pb-2 text-sm text-secondary" aria-hidden="true">{{ t('space.invite.expire') }}</view>
        <tl-segmented :model-value="minutes" :label="t('space.invite.expire')" :options="expires" @update:model-value="minutes = Number($event)" />
      </view>
      <tl-button :text="t('space.invite.create')" :loading="isPending" @press="create" />
    </template>
  </view>
</template>
