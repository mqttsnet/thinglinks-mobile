<script setup lang="ts">
import type { SpaceInvitation } from '../service'
import { computed, onUnmounted, ref } from 'vue'
import { t } from '@/core/i18n'
import { copyText } from '@/ui/feedback'
import { qrContentOf } from '../invitation-code'
import { isInvitationExpired } from '../invitation-expiry'

/** createdAt 是生成时的本机时间，minutes 是所选时长 */
const props = defineProps<{ invitation: SpaceInvitation, space: string, role: string, createdAt: number, minutes: number, regenerating?: boolean }>()
const emit = defineEmits<{ again: [], revoke: [] }>()

const now = ref(Date.now())
const timer = setInterval(() => { now.value = Date.now() }, 1000)
onUnmounted(() => clearInterval(timer))
const expired = computed(() => isInvitationExpired(props.createdAt, props.minutes, now.value))
</script>

<template>
  <tl-card>
    <view class="flex flex-col items-center gap-3 px-4 py-5 text-center">
      <view class="invitation-card__space font-semibold text-primary">{{ space }}</view>
      <view class="text-sm text-secondary">{{ t('space.invite.scanHint', role) }}</view>
      <view class="invitation-card__code">
        <tl-qr-code :content="qrContentOf(invitation)" :label="t('space.invite.qrCode')" />
        <view v-if="expired" class="invitation-card__expired flex flex-col items-center justify-center gap-3 bg-inset" role="alert">
          <view class="font-medium text-primary">{{ t('space.invite.expired') }}</view>
          <tl-button :text="t('space.invite.again')" :loading="regenerating" @press="emit('again')" />
        </view>
      </view>
      <view v-if="!expired" class="text-sm text-secondary">{{ t('space.member.invitation.expire', invitation.expireTime) }}</view>
      <view v-if="!expired" class="invitation-card__actions flex gap-3">
        <view class="flex-1">
          <tl-button :text="t('space.invite.copyCode')" variant="secondary" @press="copyText(invitation.token)" />
        </view>
        <view class="flex-1">
          <tl-button :text="t('space.invite.revoke')" variant="danger" @press="emit('revoke')" />
        </view>
      </view>
    </view>
  </tl-card>
</template>

<style>
.invitation-card__space {
  font-size: 36rpx;
  word-break: break-word;
}

.invitation-card__code {
  position: relative;
  overflow: hidden;
  border-radius: var(--tl-radius-s);
}

/* 完全盖住，失效的二维码不能再被扫到 */
.invitation-card__expired {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
}

.invitation-card__actions {
  align-self: stretch;
}
</style>
