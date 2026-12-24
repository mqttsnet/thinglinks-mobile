<script setup lang="ts">
import { computed } from 'vue'
import { useLargeText } from '@/core/large-text'
import { fitsInRow } from './segmented-layout'

/** 几个选项里选一个，最多 4 项，再多就用列表。label 只给读屏用。放不下时竖着排 */
const props = defineProps<{
  modelValue: string | number
  label: string
  options: { value: string | number, text: string }[]
  disabled?: boolean
}>()
const emit = defineEmits<{ 'update:modelValue': [value: string | number] }>()

const large = useLargeText()
const isRow = computed(() => fitsInRow(props.options.map(({ text }) => text), large.value ? 38 : 30))

function select(value: string | number) {
  if (!props.disabled && value !== props.modelValue) emit('update:modelValue', value)
}
</script>

<template>
  <view class="tl-segmented flex bg-track" :class="[isRow ? 'flex-row' : 'flex-col', { 'opacity-40': disabled, 'tl-segmented--large': large }]" role="radiogroup" :aria-label="label" :aria-disabled="disabled">
    <view
      v-for="option in options"
      :key="option.value"
      class="tl-segmented__option flex items-center justify-center px-2 text-center"
      :class="[option.value === modelValue ? 'tl-segmented__option--selected font-semibold text-brand' : 'text-secondary', { 'flex-1': isRow }]"
      role="radio"
      :aria-checked="option.value === modelValue"
      :aria-disabled="disabled"
      @click="select(option.value)"
    >
      {{ option.text }}
    </view>
  </view>
</template>

<style>
.tl-segmented {
  padding: 6rpx;
  font-size: 30rpx;
  border-radius: var(--tl-radius-m);
}

.tl-segmented--large {
  font-size: 38rpx;
}

.tl-segmented__option {
  min-height: 88rpx;
  border-radius: 22rpx;
}

.tl-segmented__option--selected {
  background: var(--tl-color-surface-card);
  box-shadow: 0 2rpx 8rpx var(--tl-color-border);
}
</style>
