<script setup lang="ts">
import { t } from '@/core/i18n'

withDefaults(defineProps<{
  modelValue: string
  length?: number
  /** 错误提示，有内容时显示为错误状态 */
  error?: string
}>(), { length: 6 })
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

const input = (event: unknown) => emit('update:modelValue', (event as { detail: { value: string } }).detail.value)
</script>

<template>
  <view>
    <!-- 整体是一个输入框，系统才能把短信里的验证码一次填进来 -->
    <input
      class="tl-code-field bg-card text-primary"
      :class="{ 'tl-code-field--error': error }"
      type="number"
      text-content-type="oneTimeCode"
      :focus="true"
      :value="modelValue"
      :maxlength="length"
      :aria-label="t('auth.code.label')"
      @input="input"
    >
    <view v-if="error" class="tl-code-field__error text-danger" role="alert">{{ error }}</view>
  </view>
</template>

<style>
.tl-code-field {
  height: 112rpx;
  font-size: 48rpx;
  font-variant-numeric: tabular-nums;
  text-align: center;
  letter-spacing: 16rpx;
  border: 2rpx solid var(--tl-color-brand);
  border-radius: var(--tl-radius-m);
}

.tl-code-field--error {
  border-color: var(--tl-color-danger-text);
}

.tl-code-field__error {
  margin-top: var(--tl-space-1);
  font-size: 26rpx;
  text-align: center;
}
</style>
