<script setup lang="ts">
import { computed } from 'vue'
import { useLargeText } from '@/core/large-text'
import { fitsInRow } from './segmented-layout'

/** 几个选项里选一个，最多 4 项，再多用 tl-option-list。label 只给读屏用。放不下时竖着排。选中哪个由外面决定，所以不用 defineModel */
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
  <view class="flex p-6rpx bg-track radius-m" :class="[isRow ? 'flex-row' : 'flex-col', large ? 'text-title-m' : 'text-callout', { 'opacity-40': disabled }]" role="radiogroup" :aria-label="label" :aria-disabled="disabled">
    <view
      v-for="option in options"
      :key="option.value"
      class="flex min-h-11 items-center justify-center rounded-22rpx px-2 text-center"
      :class="[option.value === modelValue ? 'tl-segmented__selected bg-card font-semibold text-brand' : 'text-secondary', { 'flex-1': isRow }]"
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
.tl-segmented__selected {
  box-shadow: 0 2rpx 8rpx var(--tl-color-border);
}
</style>
