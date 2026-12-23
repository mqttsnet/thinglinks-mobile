<script setup lang="ts">
import { t } from '@/core/i18n'
import { useSmsSignIn } from '@/features/auth/sms'
import { useWechatSignIn } from '@/features/auth/wechat'

definePage({ style: { navigationBarTitleText: '登录' } })

const { mobile, mobileError, code, codeError, sentTo, step, seconds, sending, signingIn, requestCode, resend, submit } = useSmsSignIn()
const { appId, signIn: signInWithWechat, signingIn: signingInWithWechat } = useWechatSignIn()
</script>

<template>
  <account-scaffold v-if="step === 'mobile'" illustration="sign-in">
    <tl-text-field v-model="mobile" :label="t('auth.mobile.label')" :placeholder="t('auth.mobile.placeholder')" :error="mobileError" keyboard="number" :maxlength="11" />
    <view class="text-sm text-secondary">{{ t('auth.signIn.subtitle') }}</view>
    <tl-button :text="t('auth.code.send')" :loading="sending" @press="requestCode" />
    <tl-button v-if="appId" :text="t('auth.wechat.signIn')" variant="secondary" :loading="signingInWithWechat" @press="signInWithWechat" />
  </account-scaffold>
  <account-scaffold v-else illustration="code">
    <view class="text-center text-secondary">{{ t('auth.code.sent', sentTo) }}</view>
    <tl-code-field v-model="code" :error="codeError" />
    <tl-button :text="t('auth.signIn.title')" :loading="signingIn" :disabled="code.length < 6" @press="submit" />
    <tl-button :text="seconds ? t('auth.code.countdown', seconds) : t('auth.code.resend')" variant="secondary" :loading="sending" :disabled="seconds > 0" @press="resend" />
    <view class="py-3 text-center text-brand" role="button" @click="step = 'mobile'">{{ t('auth.mobile.change') }}</view>
  </account-scaffold>
</template>
