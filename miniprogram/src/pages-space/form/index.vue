<script setup lang="ts">
import type { LoadState } from '@/ui/load-state'
import { computed, reactive, ref, watch } from 'vue'
import { t } from '@/core/i18n'
import { useHomeSpace } from '@/features/space/home-space'
import { useSaveSpace, useSpace } from '@/features/space/queries'
import { usePageParams, usePageTitle } from '@/navigation'
import { loadStateOf } from '@/ui/load-state'
import { useOnce } from '@/ui/once'

definePage({ style: { navigationBarTitleText: '创建空间' } })

const params = usePageParams<'space/form'>()
/** 没有编号时是创建 */
const id = computed(() => params.value?.id)
const spaceQuery = useSpace(id)
const { mutate: save, isPending } = useSaveSpace()
const homeSpace = useHomeSpace()
usePageTitle(() => id.value && t('space.edit.title'))

const form = reactive({ name: '', address: '', remark: '' })
const nameError = ref('')
useOnce(() => spaceQuery.data.value, ({ spaceName, fullName, remark }) => { Object.assign(form, { name: spaceName, address: fullName ?? '', remark: remark ?? '' }) })
/** 页面参数还没有取到时，不知道是创建还是编辑 */
const state = computed((): LoadState | undefined => {
  if (!params.value) return { kind: 'loading' }
  return id.value ? loadStateOf(spaceQuery) : undefined
})
watch(() => form.name, () => { nameError.value = '' })

function submit() {
  if (!form.name.trim()) {
    nameError.value = t('space.form.name.required')
    return
  }
  save({ ...form, id: id.value }, {
    onSuccess(space) {
      // 刚创建的，首页直接显示它
      if (!id.value) homeSpace.show(space)
      uni.navigateBack()
    },
  })
}
</script>

<template>
  <view class="flex flex-col gap-4 p-4">
    <load-state-view v-if="state" :state="state" />
    <template v-else>
      <tl-text-field v-model="form.name" :label="t('space.form.name')" :error="nameError" :maxlength="50" />
      <tl-text-field v-model="form.address" :label="t('space.form.address')" :maxlength="500" />
      <tl-text-field v-model="form.remark" :label="t('space.form.remark')" :maxlength="500" multiline />
      <tl-button :text="t('common.save')" :loading="isPending" @press="submit" />
    </template>
  </view>
</template>
