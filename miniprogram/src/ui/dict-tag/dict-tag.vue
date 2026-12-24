<script setup lang="ts">
import { computed } from 'vue'
import { language } from '@/core/i18n'
import { dictTextOf, dictToneOf } from '@/features/dict/dict-item'
import { useDict } from '@/features/dict/queries'

/** 用字典里的名称和颜色显示一个值。还没有取到、取不到或者字典里没有时显示原值 */
const props = defineProps<{ type: string, value: string }>()
const { data: items } = useDict(() => props.type)
const item = computed(() => items.value?.find(({ key }) => key === props.value))
</script>

<template>
  <tl-tag :text="item ? dictTextOf(item, language) : value" :tone="item && dictToneOf(item)" />
</template>
