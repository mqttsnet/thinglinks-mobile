<script setup lang="ts">
import { computed } from 'vue'
import { language } from '@/core/i18n'
import { dictChoicesOf, dictTextOf } from '@/features/dict/dict-item'
import { useDict } from '@/features/dict/queries'
import { useLoadState } from '@/ui/load-state'

/** 从字典里选一项，放在卡片里占一行。4 项以内直接列出来，更多时点开再选。还没有选时 modelValue 不传 */
const props = defineProps<{ title: string, type: string, modelValue?: string }>()
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

const query = useDict(() => props.type)
const state = useLoadState(query)
const options = computed(() => dictChoicesOf(query.data.value ?? [], props.modelValue).map(item => ({ value: item.key, text: dictTextOf(item, language.value) })))
const fits = computed(() => options.value.length > 0 && options.value.length <= 4)
</script>

<template>
  <choice-row v-if="!state && !fits" :title="title" :options="options" :model-value="modelValue" @update:model-value="emit('update:modelValue', $event)" />
  <view v-else class="px-4 py-3">
    <!-- 取不到时也要看得出是哪一项 -->
    <view class="pb-2 text-subhead text-secondary" :aria-hidden="!state">{{ title }}</view>
    <load-state-view v-if="state" :state="state" />
    <tl-segmented v-else :model-value="modelValue ?? ''" :label="title" :options="options" @update:model-value="emit('update:modelValue', $event as string)" />
  </view>
</template>
