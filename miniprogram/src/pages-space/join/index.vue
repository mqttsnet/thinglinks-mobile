<script setup lang="ts">
import { ref } from 'vue'
import { t } from '@/core/i18n'
import { useInvitationEntry } from '@/features/space/invitation-entry'
import { usePageTitle } from '@/navigation'

usePageTitle(() => t('space.join.title'))

const text = ref('')
const { enter } = useInvitationEntry()
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-text-field v-model="text" :label="t('space.invite.code')" :placeholder="t('space.join.placeholder')" :maxlength="500" />
    <tl-button :text="t('space.join.next')" :disabled="!text.trim()" @press="enter(text)" />
  </view>
</template>
