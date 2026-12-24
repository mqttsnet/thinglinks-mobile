<script setup lang="ts">
/** 从一列选项里选一个，选项多或者文字长时用；少于 4 项时可以用 tl-segmented，参数相同。label 只给读屏用 */
const props = defineProps<{
  modelValue: string | number
  label: string
  options: { value: string | number, text: string }[]
  disabled?: boolean
}>()
const emit = defineEmits<{ 'update:modelValue': [value: string | number] }>()

function select(value: string | number) {
  if (!props.disabled && value !== props.modelValue) emit('update:modelValue', value)
}
</script>

<template>
  <tl-card>
    <view :class="{ 'opacity-40': disabled }" role="radiogroup" :aria-label="label" :aria-disabled="disabled">
      <view
        v-for="option in options"
        :key="option.value"
        class="flex min-h-12 items-center gap-3 px-4 py-3 text-primary"
        :hover-class="disabled ? 'none' : 'bg-inset'"
        role="radio"
        :aria-checked="option.value === modelValue"
        :aria-disabled="disabled"
        @click="select(option.value)"
      >
        <text class="min-w-0 flex-1 break-word">{{ option.text }}</text>
        <view v-if="option.value === modelValue" class="i-tl-check shrink-0 text-xl text-brand" />
      </view>
    </view>
  </tl-card>
</template>
