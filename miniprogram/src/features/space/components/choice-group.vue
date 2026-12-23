<script setup lang="ts">
/** 几个选项里选一个。locked 的选项可以点，由外面提示原因 */
defineProps<{
  modelValue: string | number
  label: string
  options: { value: string | number, text: string, locked?: boolean }[]
}>()
const emit = defineEmits<{ 'update:modelValue': [value: string | number], 'locked': [] }>()
</script>

<template>
  <view role="radiogroup" :aria-label="label">
    <view class="pb-2 text-sm text-secondary">{{ label }}</view>
    <view class="flex gap-2">
      <view
        v-for="option in options"
        :key="option.value"
        class="choice-group__option flex flex-1 items-center justify-center gap-1 bg-card px-2 text-center"
        :class="option.value === modelValue ? 'choice-group__option--selected font-medium text-brand' : 'text-primary'"
        hover-class="bg-inset"
        role="radio"
        :aria-checked="option.value === modelValue"
        @click="option.locked ? emit('locked') : emit('update:modelValue', option.value)"
      >
        <view v-if="option.locked" class="i-tl-lock text-tertiary" />
        <text>{{ option.text }}</text>
      </view>
    </view>
  </view>
</template>

<style>
.choice-group__option {
  min-height: 88rpx;
  border: 2rpx solid var(--tl-color-border);
  border-radius: var(--tl-radius-m);
}

.choice-group__option--selected {
  border-color: var(--tl-color-brand);
}
</style>
