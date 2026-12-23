<script setup lang="ts">
import { onUnload } from '@dcloudio/uni-app'
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useAccess } from '@/features/access/queries'
import InfoRow from '@/features/space/components/info-row.vue'
import SpaceThumb from '@/features/space/components/space-thumb.vue'
import { useHomeSpace } from '@/features/space/home-space'
import { useAcceptInvitation, useInvitationPreview } from '@/features/space/invitation-queries'
import { usePendingInvitation } from '@/features/space/pending-invitation'
import { spaceRoleOf } from '@/features/space/role'
import { toast } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '加入空间' } })

// 邀请码从内存里取，不经过页面地址；离开页面就清掉
const pending = usePendingInvitation()
const token = pending.code?.token
onUnload(() => pending.clear())

const { data: preview, error, refetch } = useInvitationPreview(token)
const state = computed(() => token ? loadStateOf({ data: preview.value, error: error.value, retry: refetch }) : { kind: 'empty' as const })

const { access } = useAccess()
const homeSpace = useHomeSpace()
const { mutate: accept, isPending } = useAcceptInvitation()
const join = () => accept(token!, {
  onSuccess(id) {
    homeSpace.show(id)
    // 没有首页和空间的权限时打不开详情，只提示已经加入
    const readable = access.value?.has(AppResource.home) || access.value?.has(AppResource.space)
    if (readable) uni.redirectTo({ url: `/pages-space/detail/index?id=${id}` })
    else uni.switchTab({ url: '/pages/me/index', success: () => toast(t('space.join.done', preview.value!.spaceName)) })
  },
})
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :message="state.message" :action="state.action" @action="state.run?.()" />
    <template v-else-if="preview">
      <tl-card tone="tint">
        <view class="flex flex-col items-center gap-3 px-4 py-6 text-center">
          <space-thumb />
          <view class="preview__name font-semibold text-primary">{{ preview.spaceName }}</view>
        </view>
      </tl-card>
      <tl-card>
        <info-row v-if="preview.inviterNickName" :label="t('space.join.preview.inviter')" :value="preview.inviterNickName" />
        <info-row :label="t('space.join.preview.role')" :value="t(`space.role.${spaceRoleOf(preview.memberType)}`)" />
        <info-row :label="t('space.join.preview.expire')" :value="preview.expireTime" />
      </tl-card>
      <view class="mt-3">
        <tl-button :text="t('space.join.action')" :loading="isPending" @press="join" />
      </view>
    </template>
  </view>
</template>

<style>
.preview__name {
  font-size: 40rpx;
  word-break: break-word;
}
</style>
