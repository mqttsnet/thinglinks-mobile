<script setup lang="ts">
import type { SpaceInvitation } from '../service'
import { computed, onUnmounted, ref } from 'vue'
import { dateTimeOf } from '@/core/date-time'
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
      <view class="text-title-s font-semibold text-primary break-word">{{ space }}</view>
      <view class="text-subhead text-secondary">{{ t('space.invite.scanHint', role) }}</view>
      <view class="relative overflow-hidden radius-s">
        <tl-qr-code :content="qrContentOf(invitation)" :label="t('space.invite.qrCode')" />
        <!-- 完全盖住，失效的二维码不能再被扫到 -->
        <view v-if="expired" class="absolute bottom-0 left-0 right-0 top-0 flex flex-col items-center justify-center gap-3 bg-inset" role="alert">
          <view class="font-medium text-primary">{{ t('space.invite.expired') }}</view>
          <tl-button :text="t('space.invite.again')" :loading="regenerating" @press="emit('again')" />
        </view>
      </view>
      <view v-if="!expired" class="text-subhead text-secondary">{{ t('space.member.invitation.expire', dateTimeOf(invitation.expireTime)) }}</view>
      <view v-if="!expired" class="flex flex-wrap gap-3 self-stretch">
        <view class="flex-text">
          <tl-button :text="t('space.invite.copyCode')" variant="secondary" @press="copyText(invitation.token)" />
        </view>
        <view class="flex-text">
          <tl-button :text="t('space.invite.revoke')" variant="danger" @press="emit('revoke')" />
        </view>
      </view>
    </view>
  </tl-card>
</template>
