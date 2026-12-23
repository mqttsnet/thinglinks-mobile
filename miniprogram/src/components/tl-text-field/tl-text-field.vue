<script setup lang="ts">
import { ref } from 'vue'

withDefaults(defineProps<{
  modelValue: string
  label?: string
  placeholder?: string
  /** 错误提示，有内容时显示为错误状态 */
  error?: string
  keyboard?: 'text' | 'number'
  maxlength?: number
  multiline?: boolean
}>(), { keyboard: 'text', maxlength: 140 })
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

const focused = ref(false)
const input = (event: unknown) => emit('update:modelValue', (event as { detail: { value: string } }).detail.value)
</script>

<template>
  <view>
    <view v-if="label" class="tl-text-field__label text-secondary">{{ label }}</view>
    <view class="tl-text-field__box bg-card" :class="{ 'tl-text-field__box--focused': focused, 'tl-text-field__box--error': error }">
      <textarea
        v-if="multiline"
        class="tl-text-field__input tl-text-field__input--multiline bg-card text-primary"
        placeholder-class="tl-text-field__placeholder"
        auto-height
        disable-default-padding
        :value="modelValue"
        :placeholder="placeholder"
        :maxlength="maxlength"
        :aria-label="label || placeholder"
        @input="input"
        @focus="focused = true"
        @blur="focused = false"
      />
      <input
        v-else
        class="tl-text-field__input bg-card text-primary"
        placeholder-class="tl-text-field__placeholder"
        :type="keyboard"
        :value="modelValue"
        :placeholder="placeholder"
        :maxlength="maxlength"
        :aria-label="label || placeholder"
        @input="input"
        @focus="focused = true"
        @blur="focused = false"
      >
    </view>
    <view v-if="error" class="tl-text-field__error text-danger" role="alert">{{ error }}</view>
  </view>
</template>

<style>
.tl-text-field__label {
  margin-bottom: var(--tl-space-2);
  font-size: 28rpx;
}

.tl-text-field__box {
  padding: 0 var(--tl-space-4);
  border: 2rpx solid var(--tl-color-border);
  border-radius: var(--tl-radius-m);
}

.tl-text-field__box--focused {
  border-color: var(--tl-color-brand);
}

.tl-text-field__box--error {
  border-color: var(--tl-color-danger-text);
}

.tl-text-field__input {
  width: 100%;
  height: 96rpx;
  font-size: 32rpx;
}

.tl-text-field__input--multiline {
  height: auto;
  min-height: 144rpx;
  padding: var(--tl-space-3) 0;
}

.tl-text-field__placeholder {
  color: var(--tl-color-text-tertiary);
}

.tl-text-field__error {
  margin-top: var(--tl-space-1);
  font-size: 26rpx;
}
</style>
