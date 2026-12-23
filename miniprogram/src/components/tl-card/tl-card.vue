<template>
  <view class="tl-card bg-card">
    <slot />
  </view>
</template>

<style>
.tl-card {
  overflow: hidden;
  border-radius: var(--tl-radius-l);
}
</style>
