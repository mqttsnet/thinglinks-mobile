<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useAccess } from '@/features/access/queries'
import ChoiceGroup from '@/features/space/components/choice-group.vue'
import InvitationCard from '@/features/space/components/invitation-card.vue'
import { whenGranted } from '@/features/space/permission'
import { useInvite, useSpace } from '@/features/space/queries'
import { spaceRoleOf } from '@/features/space/role'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '邀请成员' } })

const id = ref('')
onLoad((query) => { id.value = query?.id ?? '' })

const { data: space, error, refetch } = useSpace(id)
const { access } = useAccess()
const { data: invitation, mutate: invite, isPending, reset } = useInvite()

const role = ref<'member' | 'admin'>('member')
const minutes = ref(30)
// 换了选项，已经生成的邀请码就对不上了
watch([role, minutes], () => reset())
const expires = [
  { value: 30, text: t('space.invite.expire.minutes30') },
  { value: 120, text: t('space.invite.expire.hours2') },
  { value: 1440, text: t('space.invite.expire.hours24') },
]

const permissions = computed(() => {
  if (!space.value || !access.value) return undefined
  const mine = spaceRoleOf(space.value.memberType)
  return { invite: access.value.check('manage-members', mine), admin: access.value.check('assign-admin', mine) }
})
const roles = computed(() => {
  const admin = permissions.value?.admin ?? 'hidden'
  return [
    { value: 'member', text: t('space.role.member') },
    ...(admin === 'hidden' ? [] : [{ value: 'admin', text: t('space.role.admin'), locked: admin !== 'granted' }]),
  ]
})
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-state-view v-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else-if="!permissions" kind="loading" />
    <tl-state-view v-else-if="permissions.invite !== 'granted'" kind="forbidden" />
    <template v-else>
      <choice-group v-model="role" :label="t('space.invite.role')" :options="roles" @locked="whenGranted(permissions.admin, () => {})" />
      <choice-group v-model="minutes" :label="t('space.invite.expire')" :options="expires" />
      <tl-button :text="t('space.invite.create')" :loading="isPending" @press="invite({ id, admin: role === 'admin', minutes })" />
      <invitation-card v-if="invitation" :invitation="invitation" />
    </template>
  </view>
</template>
