<script setup lang="ts">
import { t } from '@/core/i18n'

/** 必须更新时只有“去更新”，一般的更新还可以推迟或者跳过 */
defineProps<{ required: boolean, version: string, notes?: string, updating: boolean }>()
const emit = defineEmits<{ update: [], later: [], skip: [] }>()
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-card tone="tint">
      <view class="flex flex-col items-center gap-3 px-4 py-6 text-center">
        <view class="i-tl-refresh text-2xl text-brand" />
        <view class="text-lg font-semibold text-primary" role="heading">{{ t('update.title', version) }}</view>
        <view v-if="required" class="text-secondary">{{ t('update.required') }}</view>
      </view>
    </tl-card>
    <tl-card v-if="notes">
      <view class="update-screen__notes p-4 text-secondary">{{ notes }}</view>
    </tl-card>
    <tl-button :text="t('update.action')" :loading="updating" @press="emit('update')" />
    <template v-if="!required">
      <tl-button :text="t('update.later')" variant="secondary" @press="emit('later')" />
      <view class="py-3 text-center text-secondary" role="button" @click="emit('skip')">{{ t('update.skip') }}</view>
    </template>
  </view>
</template>

<style>
.update-screen__notes {
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
