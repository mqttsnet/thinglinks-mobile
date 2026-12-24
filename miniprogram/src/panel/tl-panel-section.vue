<script setup lang="ts">
import type { PanelContext } from './context'

/** 给下面的组件分组：标题，可以带一段备注 */
defineProps<{ context: PanelContext }>()
</script>

<template>
  <view class="px-1 pt-3">
    <view v-if="context.item.title" class="tl-panel-section__title font-semibold text-primary" role="heading">{{ context.item.title }}</view>
    <view v-if="context.item.options.note" class="tl-panel-section__note text-secondary">{{ context.item.options.note }}</view>
  </view>
</template>

<style>
.tl-panel-section__title {
  font-size: var(--tl-panel-title, 32rpx);
}

.tl-panel-section__note {
  margin-top: 4rpx;
  font-size: var(--tl-panel-hint, 26rpx);
  word-break: break-word;
}
</style>
