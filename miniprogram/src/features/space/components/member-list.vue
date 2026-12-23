<script setup lang="ts">
import type { MemberAction, MemberRow } from '../members'

defineProps<{ members: MemberRow[] }>()
const emit = defineEmits<{ action: [member: MemberRow, action: MemberAction] }>()

function choose(member: MemberRow) {
  uni.showActionSheet({
    itemList: member.actions.map(action => action.text),
    success: ({ tapIndex }) => emit('action', member, member.actions[tapIndex]),
    // 用户取消
    fail: () => undefined,
  })
}
</script>

<template>
  <tl-card>
    <tl-list-row v-for="member in members" :key="member.id" :title="member.name" :navigates="member.actions.length > 0" @press="choose(member)">
      <template #leading>
        <view class="i-tl-user text-xl text-secondary" />
      </template>
      <template #trailing>
        <text class="text-sm text-secondary">{{ member.role }}</text>
      </template>
    </tl-list-row>
  </tl-card>
</template>
