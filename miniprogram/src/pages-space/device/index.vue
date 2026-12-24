<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import DeviceInfo from '@/features/space/components/device-info.vue'
import DeviceList from '@/features/space/components/device-list.vue'
import { useChildDevices, useFavorites, useToggleFavorite, useUnbindDevice } from '@/features/space/device-queries'
import { deviceNameOf, isGateway, MAX_FAVORITES } from '@/features/space/service'
import { useSpacePage } from '@/features/space/space-page'
import { navigate, usePageParams } from '@/navigation'
import { confirm, toast } from '@/ui/feedback'
import { useLoadState } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '设备' } })

const { id, space, access, guard, state } = useSpacePage()
const params = usePageParams<'space/device'>()
const device = computed(() => space.value?.devices.find(({ deviceIdentification }) => deviceIdentification === params.value?.device))
const deviceId = computed(() => device.value?.deviceIdentification ?? '')

const gateway = computed(() => {
  const gatewayId = device.value?.gatewayIdentification
  const found = space.value?.devices.find(({ deviceIdentification }) => deviceIdentification === gatewayId)
  return found ? deviceNameOf(found) : gatewayId ?? undefined
})

const { data: favorites } = useFavorites(id, { enabled: () => !!access.value?.has(AppResource.home) })
/** 还没取到，或者没有首页权限时是 undefined，不显示这一项 */
const favorite = computed(() => favorites.value?.some(({ deviceIdentification }) => deviceIdentification === deviceId.value))
const { mutate: toggleFavorite } = useToggleFavorite()
const toggle = () => toggleFavorite({ id: id.value, device: deviceId.value, add: !favorite.value }, {
  onSuccess: (saved) => { if (!saved) toast(t('favorite.edit.limit', MAX_FAVORITES)) },
})

// 子设备接口属于“设备”菜单，没有这个菜单时请求只会被拒绝
const showsChildren = computed(() => !!device.value && isGateway(device.value) && !!access.value?.has(AppResource.device))
const childrenQuery = useChildDevices(id, () => deviceId.value || undefined, () => showsChildren.value)
const children = childrenQuery.data
const childrenState = useLoadState(childrenQuery)

const edit = guard('edit', () => navigate('space/device-form', { id: id.value, device: deviceId.value }))

const { mutate: unbind } = useUnbindDevice()
const remove = guard('unbind-device', async () => {
  const message = isGateway(device.value!) ? 'space.device.unbind.confirmGateway' : 'space.device.unbind.confirm'
  if (await confirm(t(message), { danger: true })) unbind({ id: id.value, device: deviceId.value }, { onSuccess: () => uni.navigateBack() })
})
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <load-state-view v-if="state" :state="state" />
    <tl-state-view v-else-if="!device" kind="empty" :title="t('space.device.gone')" />
    <template v-else>
      <device-info :device="device" :gateway="gateway" />

      <tl-card v-if="edit.visible">
        <tl-list-row :title="t('space.device.edit')" icon="i-tl-edit" navigates :locked="edit.locked" @press="edit.press" />
      </tl-card>
      <tl-button v-if="favorite !== undefined" :text="favorite ? t('favorite.remove') : t('favorite.add')" variant="secondary" @press="toggle" />

      <view v-if="showsChildren">
        <section-title :title="t('space.device.children')" />
        <tl-card v-if="childrenState">
          <load-state-view :state="childrenState" />
        </tl-card>
        <view v-else-if="!children?.length" class="px-1 text-sm text-secondary">{{ t('space.device.children.empty') }}</view>
        <device-list v-else :devices="children" @open="navigate('space/device', { id, device: $event })" />
      </view>

      <tip-card v-if="device.followsGateway" :text="t('space.device.followsGateway')" />
      <tl-button v-else-if="remove.visible" :text="t('space.device.unbind')" variant="danger" @press="remove.press" />
    </template>
  </view>
</template>
