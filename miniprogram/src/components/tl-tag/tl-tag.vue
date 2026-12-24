<script setup lang="ts">
withDefaults(defineProps<{ text: string, tone?: 'neutral' | 'brand' | 'ok' | 'warn' | 'danger' }>(), { tone: 'neutral' })

const styles = {
  neutral: 'bg-inset text-secondary',
  brand: 'bg-brand-soft text-brand',
  ok: 'bg-ok-soft text-ok',
  warn: 'bg-warn-soft text-warn',
  danger: 'bg-danger-soft text-danger',
}
</script>

<template>
  <view class="inline-block whitespace-nowrap rounded-full px-2 py-4rpx text-caption font-medium leading-normal" :class="styles[tone]">{{ text }}</view>
</template>
