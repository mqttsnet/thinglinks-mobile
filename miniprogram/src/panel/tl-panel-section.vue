<script setup lang="ts">
import type { PanelContext } from './context'

/** 给下面的组件分组：标题，可以带一段备注 */
defineProps<{ context: PanelContext }>()
</script>

<template>
  <view class="px-1 pt-3">
    <view v-if="context.item.title" class="text-body font-semibold text-primary" role="heading">{{ context.item.title }}</view>
    <view v-if="context.item.options.note" class="mt-4rpx text-footnote text-secondary break-word">{{ context.item.options.note }}</view>
  </view>
</template>
