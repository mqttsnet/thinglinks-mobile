<script setup lang="ts">
/**
 * 开关。label 只给读屏用，旁边另外写文字。waiting 时不能点，位置不变。
 * 没有用系统的 switch，也没有用 defineModel：小程序里它们点了以后自己先变，外面没有采纳时会和 modelValue 不一致
 */
const props = defineProps<{ modelValue: boolean, label: string, disabled?: boolean, waiting?: boolean }>()
const emit = defineEmits<{ 'update:modelValue': [value: boolean] }>()

function toggle() {
  if (!props.disabled && !props.waiting) emit('update:modelValue', !props.modelValue)
}
</script>

<template>
  <view
    class="tl-switch flex shrink-0 items-center justify-center"
    :class="{ 'opacity-40': disabled }"
    role="switch"
    :aria-label="label"
    :aria-checked="modelValue"
    :aria-disabled="disabled || waiting"
    @click.stop="toggle"
  >
    <view class="tl-switch__track" :class="modelValue ? 'tl-switch__track--on bg-brand-fill' : 'bg-track'">
      <view class="tl-switch__thumb flex items-center justify-center text-brand">
        <tl-loading v-if="waiting" />
      </view>
    </view>
  </view>
</template>

<style>
.tl-switch {
  width: 104rpx;
  height: 88rpx;
}

.tl-switch__track {
  box-sizing: border-box;
  width: 104rpx;
  height: 64rpx;
  padding: 6rpx;
  border-radius: 32rpx;
  transition: background 160ms ease-out;
}

.tl-switch__thumb {
  width: 52rpx;
  height: 52rpx;
  background: var(--tl-color-brand-on);
  border-radius: 26rpx;
  transition: transform 160ms ease-out;
}

.tl-switch__track--on .tl-switch__thumb {
  transform: translateX(40rpx);
}

@media (prefers-reduced-motion: reduce) {
  .tl-switch__track,
  .tl-switch__thumb {
    transition: none;
  }
}
</style>
