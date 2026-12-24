<script setup lang="ts">
import { computed, ref } from 'vue'

const props = withDefaults(defineProps<{
  label?: string
  placeholder?: string
  /** 错误提示，有内容时显示为错误状态 */
  error?: string
  keyboard?: 'text' | 'number'
  maxlength?: number
  multiline?: boolean
}>(), { keyboard: 'text', maxlength: 140 })
const model = defineModel<string>({ required: true })

const focused = ref(false)
/** 光标在输入框里时读不到下面的错误，所以放进名称 */
const name = computed(() => [props.label || props.placeholder, props.error].filter(Boolean).join(' '))
const input = (event: unknown) => { model.value = (event as { detail: { value: string } }).detail.value }
</script>

<template>
  <view>
    <view v-if="label" class="mb-2 text-subhead text-secondary">{{ label }}</view>
    <view class="tl-text-field__box px-4 bg-card radius-m" :class="{ 'tl-text-field__box--focused': focused, 'tl-text-field__box--error': error }">
      <textarea
        v-if="multiline"
        class="tl-text-field__multiline w-full py-3 text-body bg-card text-primary"
        placeholder-class="tl-text-field__placeholder"
        auto-height
        disable-default-padding
        :value="model"
        :placeholder="placeholder"
        :maxlength="maxlength"
        :aria-label="name"
        :aria-invalid="!!error"
        @input="input"
        @focus="focused = true"
        @blur="focused = false"
      />
      <input
        v-else
        class="h-12 w-full text-body bg-card text-primary"
        placeholder-class="tl-text-field__placeholder"
        :type="keyboard"
        :value="model"
        :placeholder="placeholder"
        :maxlength="maxlength"
        :aria-label="name"
        :aria-invalid="!!error"
        @input="input"
        @focus="focused = true"
        @blur="focused = false"
      >
    </view>
    <view v-if="error" class="mt-1 text-footnote text-danger" role="alert">{{ error }}</view>
  </view>
</template>

<style>
.tl-text-field__box {
  border: 2rpx solid var(--tl-color-border);
}

.tl-text-field__box--focused {
  border-color: var(--tl-color-brand);
}

.tl-text-field__box--error {
  border-color: var(--tl-color-danger-text);
}

.tl-text-field__multiline {
  height: auto;
  min-height: 144rpx;
}

.tl-text-field__placeholder {
  color: var(--tl-color-text-tertiary);
}
</style>
