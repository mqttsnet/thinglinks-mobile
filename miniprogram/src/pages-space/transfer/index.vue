<script setup lang="ts">
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { useTransferSpace } from '@/features/space/queries'
import { roleToneOf, spaceRoleOf } from '@/features/space/role'
import { useSpacePage } from '@/features/space/space-page'
import { useMe } from '@/features/user/queries'
import { confirm, toast } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '转让空间' } })

const { id, space, state: spaceState } = useSpacePage('transfer')
const { data: me, error, refetch } = useMe()
const { mutate: transfer } = useTransferSpace()

const state = computed(() => spaceState.value ?? loadStateOf({ data: me.value, error: error.value, retry: refetch }))
const members = computed(() => (space.value?.members ?? []).filter(({ userId }) => userId !== me.value?.id)
  .map(({ userId, nickName, memberType }) => ({ id: userId, name: nickName || userId, role: spaceRoleOf(memberType) })))

async function choose(member: { id: string, name: string }) {
  if (!await confirm(t('space.transfer.confirm', member.name), { action: t('space.transfer.action'), danger: true })) return
  transfer({ id: id.value, userId: member.id }, {
    async onSuccess() {
      await uni.navigateBack()
      toast(t('space.transfer.done'))
    },
  })
}
</script>

<template>
  <view class="p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="!members.length" kind="empty" :title="t('space.transfer.empty')" />
    <tl-card v-else>
      <tl-list-row v-for="member in members" :key="member.id" :title="member.name" navigates @press="choose(member)">
        <template #leading>
          <tl-avatar :name="member.name" />
        </template>
        <template #trailing>
          <tl-tag :text="t(`space.role.${member.role}`)" :tone="roleToneOf(member.role)" />
        </template>
      </tl-list-row>
    </tl-card>
  </view>
</template>
