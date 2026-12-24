<script setup lang="ts">
import { onShow, onUnload } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { versionWatch } from '@/app/version'
import { t } from '@/core/i18n'
import { navigate } from '@/navigation'
import { applyUpdate } from '@/platform/update'
import { notice } from '@/ui/feedback'
import UpdateScreen from '../components/update-screen.vue'

definePage({ style: { navigationBarTitleText: '版本更新' } })

const update = versionWatch.current.value
const updating = ref(false)
const isRequired = update?.advice === 'required'

const leave = () => { uni.navigateBack({ fail: () => navigate('home') }) }
// 直接打开这一页时没有内容
if (!update) navigate('home')
// 必须更新时，微信会自动加一个回首页的按钮
onShow(() => { if (isRequired && typeof uni.hideHomeButton === 'function') uni.hideHomeButton() })
// 点返回等于以后再说
onUnload(() => { if (!isRequired) versionWatch.later() })

async function run() {
  updating.value = true
  if (!await applyUpdate()) notice(t('update.restart'))
  updating.value = false
}

function skip() {
  versionWatch.skip()
  leave()
}
</script>

<template>
  <update-screen v-if="update" :required="isRequired" :version="update.policy.latest" :notes="update.policy.notes ?? undefined" :updating="updating" @update="run" @later="leave" @skip="skip" />
</template>
