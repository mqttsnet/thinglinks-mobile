<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { reactive, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useHomeSpace } from '@/features/space/home-space'
import { useSaveSpace, useSpace } from '@/features/space/queries'
import { stateKindOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '创建空间' } })

/** 没有编号时是创建 */
const id = ref<string>()
const form = reactive({ name: '', address: '', remark: '' })
const nameError = ref('')
const ready = ref(false)

const { data: space, error, refetch } = useSpace(id)
const { mutate: save, isPending } = useSaveSpace(id)
const homeSpace = useHomeSpace()

onLoad((query) => {
  id.value = query?.id
  if (id.value) uni.setNavigationBarTitle({ title: t('space.edit.title') })
  else ready.value = true
})

// 只填一次，后台刷新不能覆盖正在填写的内容
watch(space, (value) => {
  if (!value || ready.value) return
  Object.assign(form, { name: value.spaceName, address: value.fullName ?? '', remark: value.remark ?? '' })
  ready.value = true
}, { immediate: true })
watch(() => form.name, () => { nameError.value = '' })

function submit() {
  if (!form.name.trim()) {
    nameError.value = t('space.form.name.required')
    return
  }
  save({ ...form }, {
    onSuccess(result) {
      // 创建时返回新空间的编号，首页直接显示它
      if (!id.value) homeSpace.show(result as string)
      uni.navigateBack()
    },
  })
}
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <template v-if="ready">
      <tl-text-field v-model="form.name" :label="t('space.form.name')" :error="nameError" :maxlength="50" />
      <tl-text-field v-model="form.address" :label="t('space.form.address')" :maxlength="500" />
      <tl-text-field v-model="form.remark" :label="t('space.form.remark')" :maxlength="500" multiline />
      <tl-button :text="t('common.save')" :loading="isPending" @press="submit" />
    </template>
    <tl-state-view v-else-if="error" :kind="stateKindOf(error)" :message="error.message" :action="t('common.retry')" @action="refetch()" />
    <tl-state-view v-else kind="loading" />
  </view>
</template>
