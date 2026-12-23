<script setup lang="ts">
import type { MemberAction, MemberRow } from '@/features/space/members'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { connectStatusOf } from '@/core/connect-status'
import { t } from '@/core/i18n'
import { useAccess } from '@/features/access/queries'
import MemberList from '@/features/space/components/member-list.vue'
import SpaceSummary from '@/features/space/components/space-summary.vue'
import { memberRowsOf } from '@/features/space/members'
import { whenGranted } from '@/features/space/permission'
import { useExitSpace, useRemoveMember, useSetAdmin, useSpace } from '@/features/space/queries'
import { spaceRoleOf } from '@/features/space/role'
import { useMe } from '@/features/user/queries'
import { confirm } from '@/ui/feedback'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '空间' } })

const id = ref('')
onLoad((query) => { id.value = query?.id ?? '' })

const { data: space, isLoading, error, refetch } = useSpace(id)
const { access } = useAccess()
const { data: me } = useMe()
const { mutate: setAdmin } = useSetAdmin()
const { mutate: removeMember } = useRemoveMember()
const { mutate: exit } = useExitSpace()

/** 空间、权限、我是谁都就绪后才能决定显示哪些操作 */
const view = computed(() => {
  if (!space.value || !access.value) return undefined
  const { check } = access.value
  const role = spaceRoleOf(space.value.memberType)
  return {
    space: space.value,
    members: memberRowsOf(space.value, access.value, me.value?.id),
    edit: check('edit', role),
    invite: check('manage-members', role),
    leave: check('leave', role),
    remove: check('delete', role),
  }
})

const open = (page: 'form' | 'invite') => { uni.navigateTo({ url: `/pages-space/${page}/index?id=${id.value}` }) }

const onMemberAction = (member: MemberRow, { type, permission }: MemberAction) => whenGranted(permission, async () => {
  if (type !== 'remove') setAdmin({ id: id.value, userId: member.id, admin: type === 'set-admin' })
  else if (await confirm(t('space.member.remove.confirm', member.name))) removeMember({ id: id.value, userId: member.id })
})

async function exitSpace(action: 'leave' | 'delete') {
  if (await confirm(t(`space.${action}.confirm`))) exit({ id: id.value, action }, { onSuccess: () => uni.navigateBack() })
}
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else-if="isLoading || !view" kind="loading" />
    <template v-else>
      <space-summary :space="view.space" :edit="view.edit" :invite="view.invite" @edit="whenGranted(view.edit, () => open('form'))" @invite="whenGranted(view.invite, () => open('invite'))" />

      <view class="px-4 pb-2 pt-6 text-sm text-secondary">{{ t('space.detail.devices') }}</view>
      <view v-if="view.space.devices.length" class="flex flex-col gap-2">
        <device-card
          v-for="device in view.space.devices"
          :key="device.deviceIdentification"
          :name="device.deviceName || device.deviceIdentification"
          :product="device.productName || undefined"
          :status="connectStatusOf(device.connectStatus)"
        />
      </view>
      <tl-card v-else>
        <view class="p-4 text-center text-secondary">{{ t('space.detail.devices.empty') }}</view>
      </tl-card>

      <view class="px-4 pb-2 pt-6 text-sm text-secondary">{{ t('space.detail.members') }}</view>
      <member-list :members="view.members" @action="onMemberAction" />

      <view class="flex flex-col gap-3 pt-6">
        <tl-button v-if="view.leave !== 'hidden'" :text="t('space.leave')" variant="danger" @press="whenGranted(view.leave, () => exitSpace('leave'))" />
        <tl-button v-if="view.remove !== 'hidden'" :text="t('space.delete')" variant="danger" @press="whenGranted(view.remove, () => exitSpace('delete'))" />
      </view>
    </template>
  </view>
</template>
