<script setup lang="ts">
import { ref } from 'vue'
import { t } from '@/core/i18n'
import { openAgreement } from '@/features/auth/agreements'

/** 登录前征得同意。微信自己的隐私弹窗只管调用接口，和这里是两回事 */
const emit = defineEmits<{ agree: [] }>()

const declined = ref(false)
</script>

<template>
  <account-scaffold illustration="sign-in">
    <view class="text-title-s font-semibold text-primary" role="heading">{{ t('privacy.title') }}</view>
    <view class="text-secondary">{{ t('privacy.message') }}</view>
    <!-- 列表行自带左右边距，和上面的文字对齐 -->
    <view class="-mx-4">
      <tl-list-row :title="t('privacy.terms')" navigates @press="openAgreement('terms')" />
      <tl-list-row :title="t('privacy.policy')" navigates @press="openAgreement('privacy')" />
    </view>
    <view v-if="declined" class="text-center text-subhead text-danger" role="alert">{{ t('privacy.declined') }}</view>
    <tl-button :text="t('privacy.agree')" @press="emit('agree')" />
    <tl-button v-if="!declined" :text="t('privacy.decline')" variant="secondary" @press="declined = true" />
  </account-scaffold>
</template>
