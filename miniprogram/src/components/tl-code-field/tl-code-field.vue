<script setup lang="ts">
import { t } from '@/core/i18n'

withDefaults(defineProps<{
  length?: number
  /** 错误提示，有内容时显示为错误状态 */
  error?: string
}>(), { length: 6 })
const model = defineModel<string>({ required: true })

const input = (event: unknown) => { model.value = (event as { detail: { value: string } }).detail.value }
</script>

<template>
  <view>
    <!-- 整体是一个输入框，系统才能把短信里的验证码一次填进来 -->
    <input
      class="tl-code-field text-display-s text-center tabular-nums bg-card text-primary radius-m"
      :class="{ 'tl-code-field--error': error }"
      type="number"
      text-content-type="oneTimeCode"
      :focus="true"
      :value="model"
      :maxlength="length"
      :aria-label="error ? `${t('auth.code.label')} ${error}` : t('auth.code.label')"
      :aria-invalid="!!error"
      @input="input"
    >
    <view v-if="error" class="mt-1 text-center text-footnote text-danger" role="alert">{{ error }}</view>
  </view>
</template>

<style>
.tl-code-field {
  height: 112rpx;
  letter-spacing: 16rpx;
  border: 2rpx solid var(--tl-color-brand);
}

.tl-code-field--error {
  border-color: var(--tl-color-danger-text);
}
</style>
