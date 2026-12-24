<script setup lang="ts">
import { computed } from 'vue'
import { t } from '@/core/i18n'
import { useTransferSpace } from '@/features/space/queries'
import { roleToneOf, spaceRoleOf } from '@/features/space/role'
import { useSpacePage } from '@/features/space/space-page'
import { useMe } from '@/features/user/queries'
import { usePageTitle } from '@/navigation'
import { backWithToast, confirm } from '@/ui/feedback'
import { useLoadState } from '@/ui/load-state'

usePageTitle(() => t('space.transfer.title'))

const { id, space, state: spaceState } = useSpacePage('transfer')
const meQuery = useMe()
const { mutate: transfer } = useTransferSpace()

const state = useLoadState(spaceState, meQuery)
const members = computed(() => (space.value?.members ?? []).filter(({ userId }) => userId !== meQuery.data.value?.id)
  .map(({ userId, nickName, memberType }) => ({ id: userId, name: nickName || userId, role: spaceRoleOf(memberType) })))

async function choose(member: { id: string, name: string }) {
  if (!await confirm(t('space.transfer.confirm', member.name), { action: t('space.transfer.action'), danger: true })) return
  transfer({ id: id.value, userId: member.id }, { onSuccess: () => backWithToast(t('space.transfer.done')) })
}
</script>

<template>
  <screen-scaffold gap="none">
    <load-state-view v-if="state" :state="state" />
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
  </screen-scaffold>
</template>
