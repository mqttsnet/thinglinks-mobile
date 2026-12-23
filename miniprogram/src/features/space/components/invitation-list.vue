<script setup lang="ts">
import type { SpaceInvitationRecord } from '../service'
import { t } from '@/core/i18n'
import { spaceRoleOf } from '../role'

defineProps<{ invitations: SpaceInvitationRecord[] }>()
const emit = defineEmits<{ revoke: [id: string] }>()

const detailOf = ({ inviterNickName, expireTime }: SpaceInvitationRecord) =>
  inviterNickName ? t('space.member.invitation.detail', inviterNickName, expireTime) : t('space.member.invitation.expire', expireTime)
</script>

<template>
  <tl-card>
    <view v-for="invitation in invitations" :key="invitation.id" class="flex items-center gap-3 px-4 py-2">
      <view class="i-tl-qr-code shrink-0 text-2xl text-brand" />
      <view class="min-w-0 flex-1">
        <view class="text-primary">{{ t(`space.role.${spaceRoleOf(invitation.memberType)}`) }}</view>
        <view class="mt-1 text-sm text-secondary">{{ detailOf(invitation) }}</view>
      </view>
      <view class="invitation-list__revoke flex items-center justify-end text-sm text-danger" hover-class="opacity-60" role="button" :aria-label="t('space.invite.revoke')" @click="emit('revoke', invitation.id)">
        {{ t('space.invite.revoke.action') }}
      </view>
    </view>
  </tl-card>
</template>

<style>
.invitation-list__revoke {
  flex-shrink: 0;
  min-width: 88rpx;
  min-height: 88rpx;
}
</style>
