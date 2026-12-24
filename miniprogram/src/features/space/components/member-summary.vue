<script setup lang="ts">
import type { Guarded } from '../permission'
import type { SpaceMember } from '../service'
import { t } from '@/core/i18n'

defineProps<{ members: SpaceMember[], invite: Guarded }>()
const emit = defineEmits<{ press: [] }>()
</script>

<template>
  <tl-card>
    <view class="flex items-center gap-2 px-4 py-2">
      <view class="flex min-h-11 min-w-0 flex-1 flex-wrap items-center gap-2" hover-class="opacity-60" role="button" @click="emit('press')">
        <view class="flex pl-14rpx">
          <view v-for="member in members.slice(0, 4)" :key="member.userId" class="member-summary__avatar">
            <tl-avatar :name="member.nickName || member.userId" size="s" />
          </view>
        </view>
        <view class="flex items-center gap-1 text-primary">
          <text>{{ t('space.detail.memberCount', members.length) }}</text>
          <view class="i-tl-chevron-right text-tertiary" />
        </view>
      </view>
      <view v-if="invite.visible" class="flex min-h-11 shrink-0 items-center gap-1 px-2 text-subhead font-medium text-brand" hover-class="opacity-60" role="button" @click="invite.press">
        <view v-if="invite.locked" class="i-tl-lock" role="img" :aria-label="invite.locked" />
        <view v-else class="i-tl-user-plus" />
        <text>{{ t('space.invite.action') }}</text>
      </view>
    </view>
  </tl-card>
</template>

<style>
.member-summary__avatar {
  margin-left: -14rpx;
  border-radius: 50%;
  box-shadow: 0 0 0 4rpx var(--tl-color-surface-card);
}
</style>
