<script setup lang="ts">
import type { AgreementType } from '@/features/auth/agreements'
import { ref } from 'vue'
import { t } from '@/core/i18n'
import { openAgreement } from '@/features/auth/agreements'

/** 登录前征得同意。微信自己的隐私弹窗只管调用接口，和这里是两回事 */
const emit = defineEmits<{ agree: [] }>()

const agreements: { type: AgreementType, text: string }[] = [
  { type: 'terms', text: t('privacy.terms') },
  { type: 'privacy', text: t('privacy.policy') },
]
const declined = ref(false)
</script>

<template>
  <account-scaffold illustration="sign-in">
    <view class="text-lg font-semibold text-primary" role="heading">{{ t('privacy.title') }}</view>
    <view class="text-secondary">{{ t('privacy.message') }}</view>
    <!-- 列表行自带左右边距，和上面的文字对齐 -->
    <view class="-mx-4">
      <tl-list-row v-for="{ type, text } in agreements" :key="type" :title="text" navigates @press="openAgreement(type)" />
    </view>
    <view v-if="declined" class="text-center text-sm text-danger" role="alert">{{ t('privacy.declined') }}</view>
    <tl-button :text="t('privacy.agree')" @press="emit('agree')" />
    <tl-button v-if="!declined" :text="t('privacy.decline')" variant="secondary" @press="declined = true" />
  </account-scaffold>
</template>
