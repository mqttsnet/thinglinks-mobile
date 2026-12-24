<script setup lang="ts">
import type { ApiErrorKind } from '@/core/api-error'
import { computed } from 'vue'
import { t } from '@/core/i18n'

export type StateKind = 'loading' | 'empty' | 'error' | Exclude<ApiErrorKind, 'unavailable' | 'business'>

const props = defineProps<{ kind: StateKind, title?: string, message?: string, action?: string }>()
const emit = defineEmits<{ action: [] }>()

const defaults: Record<Exclude<StateKind, 'loading'>, { icon: string, title: string }> = {
  'empty': { icon: 'i-tl-devices', title: t('state.nothing') },
  'error': { icon: 'i-tl-alert', title: t('state.error') },
  'offline': { icon: 'i-tl-wifi-off', title: t('state.offline') },
  'forbidden': { icon: 'i-tl-lock', title: t('state.forbidden') },
  'signed-out': { icon: 'i-tl-user', title: t('state.signedOut') },
}
const content = computed(() => props.kind === 'loading' ? undefined : defaults[props.kind])
</script>

<template>
  <view class="flex flex-col items-center px-8 py-16 text-center">
    <view v-if="!content" class="text-brand">
      <tl-loading size="l" />
    </view>
    <template v-else>
      <view class="tl-state-view__icon text-tertiary" :class="content.icon" />
      <view class="tl-state-view__title mt-4 font-medium text-primary">{{ title ?? content.title }}</view>
      <view v-if="message" class="tl-state-view__message mt-1 text-secondary">{{ message }}</view>
      <view v-if="action" class="mt-6">
        <tl-button :text="action" variant="secondary" @press="emit('action')" />
      </view>
    </template>
  </view>
</template>

<style>
.tl-state-view__icon {
  width: 80rpx;
  height: 80rpx;
}

.tl-state-view__title {
  font-size: 34rpx;
}

.tl-state-view__message {
  font-size: 28rpx;
}
</style>
