<script setup lang="ts">
/** 从一列选项里选一个，放在卡片或弹层里。选项不超过 4 个时可以用 tl-segmented，参数相同。label 只给读屏用。点已经选中的也会通知，弹层靠它关闭 */
const props = defineProps<{
  modelValue: string | number
  label: string
  options: { value: string | number, text: string }[]
  disabled?: boolean
}>()
const emit = defineEmits<{ 'update:modelValue': [value: string | number] }>()

function select(value: string | number) {
  if (!props.disabled) emit('update:modelValue', value)
}
</script>

<template>
  <view :class="{ 'opacity-40': disabled }" role="radiogroup" :aria-label="label" :aria-disabled="disabled">
    <view
      v-for="option in options"
      :key="option.value"
      class="box-border flex min-h-12 items-center gap-3 px-4 py-3 text-primary"
      :hover-class="disabled ? 'none' : 'bg-inset'"
      role="radio"
      :aria-checked="option.value === modelValue"
      :aria-disabled="disabled"
      @click="select(option.value)"
    >
      <text class="min-w-0 flex-1 break-word">{{ option.text }}</text>
      <view v-if="option.value === modelValue" class="i-tl-check shrink-0 text-title-l text-brand" />
    </view>
  </view>
</template>
