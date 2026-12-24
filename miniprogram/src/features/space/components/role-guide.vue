<script setup lang="ts">
import { t } from '@/core/i18n'

const roles = ['owner', 'admin', 'member'] as const
</script>

<template>
  <tl-card tone="tint">
    <view class="flex flex-col gap-3 p-4">
      <view v-for="role in roles" :key="role">
        <view class="font-medium text-primary">{{ t(`space.role.${role}`) }}</view>
        <view class="text-subhead text-secondary">{{ t(`space.member.roles.${role}`) }}</view>
      </view>
    </view>
  </tl-card>
</template>
