<script setup lang="ts">
import type { TabPage } from '@/navigation'
import { computed } from 'vue'
import { useMenuPages } from '@/app/menu-pages'
import { textScaleStyle, useTextScale } from '@/core/text-scale'
import { navigate } from '@/navigation'

/** 标签页的版式：内容在上，标签栏固定在底部。只有“我的”时不显示标签栏 */
defineProps<{ page: TabPage }>()
const menus = useMenuPages()
const scale = useTextScale()
const items = computed(() => menus.tabs.map(({ page, text, icon }) => ({ key: page, text, icon })))
</script>

<template>
  <view class="text-body" :style="textScaleStyle(scale)">
    <view class="p-4">
      <slot />
    </view>
    <tl-tab-bar v-if="items.length > 1" :items="items" :selected="page" @select="navigate($event as TabPage)" />
  </view>
</template>
