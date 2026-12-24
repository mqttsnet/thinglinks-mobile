<script setup lang="ts">
import { computed, ref } from 'vue'
import { t } from '@/core/i18n'
import { useLargeText } from '@/core/large-text'
import { dialog } from '../tl-dialog/tl-dialog'
import { shouldClose, usePresence } from './sheet-motion'

/**
 * 从底部弹出的一块内容。往下拉标题、点外面、点关闭都会发出 close，由外面把 open 改成 false。
 * unsaved：有没保存的内容，关闭前先问。底部的按钮放进 footer 插槽
 */
const props = defineProps<{ open: boolean, title: string, unsaved?: boolean }>()
const emit = defineEmits<{ close: [] }>()

const large = useLargeText()
const { mounted, shown } = usePresence(() => props.open, 240)
const offset = ref(0)
const dragging = ref(false)
const transform = computed(() => shown.value ? `translateY(${offset.value}px)` : 'translateY(100%)')
let asking = false

async function requestClose() {
  if (asking || !props.open) return
  asking = true
  try {
    if (!props.unsaved || await dialog({ message: t('open.discard'), action: t('common.leave'), danger: true }) === 'action') emit('close')
  }
  finally {
    asking = false
    offset.value = 0
  }
}

let startY = 0
let startedAt = 0
const touchOf = (event: unknown) => (event as { touches: { clientY: number }[] }).touches[0]?.clientY ?? 0

function start(event: unknown) {
  startY = touchOf(event)
  startedAt = Date.now()
  dragging.value = true
}
function drag(event: unknown) {
  offset.value = Math.max(0, touchOf(event) - startY)
}
function release() {
  dragging.value = false
  if (shouldClose(offset.value, Date.now() - startedAt)) requestClose()
  else offset.value = 0
}
const noop = () => undefined
</script>

<template>
  <view v-if="mounted" class="tl-sheet">
    <!-- 手指在外面滑动时，后面的页面不能跟着滚 -->
    <view class="tl-sheet__mask" :class="{ 'tl-sheet__mask--shown': shown }" aria-hidden="true" @click="requestClose" @touchmove.stop.prevent="noop" />
    <view class="tl-sheet__panel flex flex-col bg-card" :class="{ 'tl-sheet__panel--dragging': dragging, 'tl-sheet--large': large }" :style="{ transform }" role="dialog" aria-modal="true" :aria-label="title">
      <view class="tl-sheet__head" @touchstart="start" @touchmove.stop.prevent="drag" @touchend="release" @touchcancel="release">
        <view class="tl-sheet__grip bg-track" aria-hidden="true" />
        <view class="flex items-center gap-2 pl-4 pr-2">
          <view class="tl-sheet__title min-w-0 flex-1 font-semibold text-primary" role="heading">{{ title }}</view>
          <tl-icon-button icon="i-tl-close" :label="t('common.close')" @press="requestClose" />
        </view>
      </view>
      <scroll-view class="tl-sheet__body" scroll-y>
        <view class="px-4 pb-4">
          <slot />
        </view>
      </scroll-view>
      <view class="tl-sheet__footer px-4 pt-2">
        <slot name="footer" />
      </view>
    </view>
  </view>
</template>

<style>
.tl-sheet {
  position: fixed;
  inset: 0;
  z-index: 100;
}

.tl-sheet__mask {
  position: absolute;
  inset: 0;
  background: var(--tl-color-overlay);
  opacity: 0;
  transition: opacity 240ms ease-out;
}

.tl-sheet__mask--shown {
  opacity: 0.4;
}

.tl-sheet__panel {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  max-height: 85vh;
  border-radius: var(--tl-radius-xl) var(--tl-radius-xl) 0 0;
  transition: transform 240ms ease-out;
}

/* 跟着手指走，不能有延迟 */
.tl-sheet__panel--dragging {
  transition: none;
}

.tl-sheet__head {
  flex-shrink: 0;
  padding-top: var(--tl-space-2);
}

.tl-sheet__grip {
  width: 72rpx;
  height: 8rpx;
  margin: 0 auto;
  border-radius: 4rpx;
}

.tl-sheet__title {
  font-size: 34rpx;
  word-break: break-word;
}

.tl-sheet--large .tl-sheet__title {
  font-size: 44rpx;
}

/* 内容少时按内容的高度，多时在里面滚动 */
.tl-sheet__body {
  max-height: 60vh;
}

.tl-sheet__footer {
  flex-shrink: 0;
  padding-bottom: calc(var(--tl-space-3) + env(safe-area-inset-bottom));
}

/* 深色时页面本来就暗，遮罩要重一些才分得清 */
@media (prefers-color-scheme: dark) {
  .tl-sheet__mask--shown {
    opacity: 0.6;
  }
}

@media (prefers-reduced-motion: reduce) {
  .tl-sheet__mask,
  .tl-sheet__panel {
    transition: none;
  }
}
</style>
