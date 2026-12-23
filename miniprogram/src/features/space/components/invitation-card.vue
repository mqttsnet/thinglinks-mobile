<script setup lang="ts">
import type { SpaceInvitation } from '../service'
import { t } from '@/core/i18n'
import { toast } from '@/ui/feedback'

defineProps<{ invitation: SpaceInvitation }>()

const copy = (code: string) => uni.setClipboardData({ data: code, success: () => toast(t('common.copied')) })
</script>

<template>
  <tl-card>
    <view class="flex flex-col gap-3 p-4 text-center">
      <view class="text-sm text-secondary">{{ t('space.invite.code') }}</view>
      <text class="invitation-card__code font-semibold text-primary" selectable user-select>{{ invitation.token }}</text>
      <view class="text-sm text-secondary">{{ t('space.invite.hint', invitation.expireTime) }}</view>
      <tl-button :text="t('common.copy')" variant="secondary" @press="copy(invitation.token)" />
    </view>
  </tl-card>
</template>

<style>
.invitation-card__code {
  font-size: 40rpx;
  word-break: break-all;
}
</style>
