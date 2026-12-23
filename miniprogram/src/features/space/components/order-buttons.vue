<script setup lang="ts">
import { t } from '@/core/i18n'

/** 小程序里长列表拖动排序不可靠，用上移、下移代替。name 给读屏说明是哪一项 */
defineProps<{ name: string, index: number, count: number, disabled?: boolean }>()
const emit = defineEmits<{ move: [to: number] }>()
</script>

<template>
  <view class="flex shrink-0">
    <tl-icon-button icon="i-tl-arrow-up" :label="`${t('common.moveUp')} ${name}`" :disabled="disabled || index === 0" @press="emit('move', index - 1)" />
    <tl-icon-button icon="i-tl-arrow-down" :label="`${t('common.moveDown')} ${name}`" :disabled="disabled || index === count - 1" @press="emit('move', index + 1)" />
  </view>
</template>
