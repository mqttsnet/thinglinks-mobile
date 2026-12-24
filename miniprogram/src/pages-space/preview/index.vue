<script setup lang="ts">
import { computed } from 'vue'
import { dateTimeOf } from '@/core/date-time'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useAccess } from '@/features/access/queries'
import InfoRow from '@/features/space/components/info-row.vue'
import SpaceThumb from '@/features/space/components/space-thumb.vue'
import { useHomeSpace } from '@/features/space/home-space'
import { takePreviewCode } from '@/features/space/invitation-preview'
import { useAcceptInvitation, useInvitationPreview } from '@/features/space/invitation-queries'
import { spaceRoleOf } from '@/features/space/role'
import { navigate, redirect, usePageTitle } from '@/navigation'
import { toast } from '@/ui/feedback'
import { useLoadState } from '@/ui/load-state'

usePageTitle(() => t('space.join.action'))

// 邀请码从内存里取，不经过页面地址
const token = takePreviewCode()?.token

const previewQuery = useInvitationPreview(token)
const preview = previewQuery.data
const missing = computed(() => token ? undefined : { kind: 'empty' as const })
const state = useLoadState(missing, previewQuery)

const { data: access } = useAccess()
const homeSpace = useHomeSpace()
const { mutate: accept, isPending } = useAcceptInvitation()
const join = () => accept(token!, {
  async onSuccess(id) {
    homeSpace.show(id)
    // 没有首页和空间的权限时打不开详情，只提示已经加入
    const readable = access.value?.has(AppResource.home) || access.value?.has(AppResource.space)
    if (readable) return redirect('space/detail', { id })
    const { spaceName } = preview.value!
    await navigate('me')
    toast(t('space.join.done', spaceName))
  },
})
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else-if="preview">
      <tl-card tone="tint">
        <view class="flex flex-col items-center gap-3 px-4 py-6 text-center">
          <space-thumb />
          <view class="text-title-l font-semibold text-primary break-word">{{ preview.spaceName }}</view>
        </view>
      </tl-card>
      <tl-card>
        <info-row v-if="preview.inviterNickName" :label="t('space.join.preview.inviter')" :value="preview.inviterNickName" />
        <info-row :label="t('space.join.preview.role')" :value="t(`space.role.${spaceRoleOf(preview.memberType)}`)" />
        <info-row :label="t('space.join.preview.expire')" :value="dateTimeOf(preview.expireTime)" />
      </tl-card>
      <view class="mt-3">
        <tl-button :text="t('space.join.action')" :loading="isPending" @press="join" />
      </view>
    </template>
  </view>
</template>
