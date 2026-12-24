<script setup lang="ts">
import { computed, ref } from 'vue'
import { t } from '@/core/i18n'

/** 点开再选的一行：左边是标题，右边是现在的值。选项不超过 4 个、要直接看到时用 tl-segmented */
const props = defineProps<{ title: string, options: { value: string, text: string }[], modelValue?: string, icon?: string }>()
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

const open = ref(false)
const current = computed(() => props.options.find(({ value }) => value === props.modelValue)?.text ?? t('common.choose'))

function select(value: string | number) {
  open.value = false
  emit('update:modelValue', value as string)
}
</script>

<template>
  <view>
    <tl-list-row :title="title" :icon="icon" :navigates="options.length > 0" @press="open = true">
      <template #trailing>
        <text class="min-w-0 text-right text-secondary break-word">{{ current }}</text>
      </template>
    </tl-list-row>
    <tl-sheet :open="open" :title="title" @close="open = false">
      <!-- 选项自带左右边距，和弹层的标题对齐 -->
      <view class="-mx-4">
        <tl-option-list :model-value="modelValue ?? ''" :label="title" :options="options" @update:model-value="select" />
      </view>
    </tl-sheet>
  </view>
</template>
