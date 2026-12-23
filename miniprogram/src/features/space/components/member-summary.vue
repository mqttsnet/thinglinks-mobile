<script setup lang="ts">
import type { SpaceMember } from '../service'
import type { Permission } from '@/features/access/access'
import { t } from '@/core/i18n'

defineProps<{ members: SpaceMember[], invite: Permission }>()
const emit = defineEmits<{ press: [], invite: [] }>()
</script>

<template>
  <tl-card>
    <view class="flex items-center gap-2 px-4 py-2">
      <view class="member-summary__members flex min-w-0 flex-1 flex-wrap items-center gap-2" hover-class="opacity-60" role="button" @click="emit('press')">
        <view class="member-summary__avatars flex">
          <view v-for="member in members.slice(0, 4)" :key="member.userId" class="member-summary__avatar">
            <tl-avatar :name="member.nickName || member.userId" size="s" />
          </view>
        </view>
        <view class="flex items-center gap-1 text-primary">
          <text>{{ t('space.detail.memberCount', members.length) }}</text>
          <view class="i-tl-chevron-right text-tertiary" />
        </view>
      </view>
      <view v-if="invite !== 'hidden'" class="member-summary__invite flex items-center gap-1 text-sm font-medium text-brand" hover-class="opacity-60" role="button" @click="emit('invite')">
        <view :class="invite === 'granted' ? 'i-tl-user-plus' : 'i-tl-lock'" />
        <text>{{ t('space.invite.action') }}</text>
      </view>
    </view>
  </tl-card>
</template>

<style>
.member-summary__members,
.member-summary__invite {
  min-height: 88rpx;
}

.member-summary__invite {
  flex-shrink: 0;
  padding: 0 var(--tl-space-2);
}

.member-summary__avatars {
  padding-left: 14rpx;
}

.member-summary__avatar {
  margin-left: -14rpx;
  border-radius: 50%;
  box-shadow: 0 0 0 4rpx var(--tl-color-surface-card);
}
</style>
