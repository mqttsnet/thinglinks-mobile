<script setup lang="ts">
import type { ApiErrorKind } from '@/core/api-error'
import { computed } from 'vue'
import { t } from '@/core/i18n'

export type StateKind = 'loading' | 'empty' | 'error' | Exclude<ApiErrorKind, 'unavailable' | 'business'>

const props = defineProps<{ kind: StateKind, title?: string, message?: string, action?: string }>()
const emit = defineEmits<{ action: [] }>()

const defaults = {
  'empty': { icon: 'i-tl-devices', title: 'state.nothing' },
  'error': { icon: 'i-tl-alert', title: 'state.error' },
  'offline': { icon: 'i-tl-wifi-off', title: 'state.offline' },
  'forbidden': { icon: 'i-tl-lock', title: 'state.forbidden' },
  'signed-out': { icon: 'i-tl-user', title: 'state.signedOut' },
} as const
const content = computed(() => props.kind === 'loading' ? undefined : defaults[props.kind])
</script>

<template>
  <view class="flex flex-col items-center px-8 py-16 text-center">
    <view v-if="!content" class="text-brand">
      <tl-loading size="l" />
    </view>
    <template v-else>
      <view class="h-10 w-10 text-tertiary" :class="content.icon" />
      <view class="mt-4 text-headline font-medium text-primary">{{ title ?? t(content.title) }}</view>
      <view v-if="message" class="mt-1 text-subhead text-secondary">{{ message }}</view>
      <view v-if="action" class="mt-6">
        <tl-button :text="action" variant="secondary" @press="emit('action')" />
      </view>
    </template>
  </view>
</template>
