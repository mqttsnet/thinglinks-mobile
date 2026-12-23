<script setup lang="ts">
import { ref } from 'vue'
import { t } from '@/core/i18n'
import { useAcceptInvitation } from '@/features/space/queries'

definePage({ style: { navigationBarTitleText: '用邀请码加入' } })

const token = ref('')
const { mutate: accept, isPending } = useAcceptInvitation()
const submit = () => accept(token.value, { onSuccess: id => uni.redirectTo({ url: `/pages-space/detail/index?id=${id}` }) })
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <tl-text-field v-model="token" :label="t('space.invite.code')" :placeholder="t('space.join.placeholder')" :maxlength="500" />
    <tl-button :text="t('space.join.action')" :loading="isPending" :disabled="!token.trim()" @press="submit" />
  </view>
</template>
