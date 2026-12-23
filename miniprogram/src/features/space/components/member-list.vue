<script setup lang="ts">
import type { MemberAction, MemberRow } from '../members'
import { t } from '@/core/i18n'
import { choose } from '@/ui/feedback'
import { roleToneOf } from '../role'

defineProps<{ members: MemberRow[] }>()
const emit = defineEmits<{ action: [member: MemberRow, action: MemberAction] }>()

async function press(member: MemberRow) {
  const action = await choose(member.actions)
  if (action) emit('action', member, action)
}
</script>

<template>
  <tl-card>
    <tl-list-row v-for="member in members" :key="member.id" :title="member.name" :detail="member.isMe ? t('space.member.me') : undefined" :navigates="member.actions.length > 0" @press="press(member)">
      <template #leading>
        <tl-avatar :name="member.name" />
      </template>
      <template #trailing>
        <tl-tag :text="t(`space.role.${member.role}`)" :tone="roleToneOf(member.role)" />
      </template>
    </tl-list-row>
  </tl-card>
</template>
