<script setup lang="ts">
import { computed } from 'vue'
import { AppResource } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import DeviceInfo from '@/features/space/components/device-info.vue'
import DeviceList from '@/features/space/components/device-list.vue'
import { useChildDevices, useFavorites, useToggleFavorite, useUnbindDevice } from '@/features/space/device-queries'
import { deviceOfParam } from '@/features/space/devices'
import { openSpacePage } from '@/features/space/navigation'
import { whenGranted } from '@/features/space/permission'
import { deviceNameOf, isGateway, MAX_FAVORITES } from '@/features/space/service'
import { useSpacePage } from '@/features/space/space-page'
import { confirm, toast } from '@/ui/feedback'
import { loadStateOf } from '@/ui/load-state'

definePage({ style: { navigationBarTitleText: '设备' } })

const { id, params, space, access, check, state } = useSpacePage()
const device = computed(() => deviceOfParam(space.value?.devices ?? [], params.value.device))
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
const { data: children, error: childrenError, refetch: refetchChildren } = useChildDevices(id, () => deviceId.value || undefined, () => showsChildren.value)
const childrenState = computed(() => loadStateOf({ data: children.value, error: childrenError.value, retry: refetchChildren }))

const { mutate: unbind } = useUnbindDevice()
async function unbindDevice() {
  const message = isGateway(device.value!) ? 'space.device.unbind.confirmGateway' : 'space.device.unbind.confirm'
  if (await confirm(t(message), { danger: true })) unbind({ id: id.value, device: deviceId.value }, { onSuccess: () => uni.navigateBack() })
}
</script>

<template>
  <view class="flex flex-col gap-3 p-4">
    <tl-state-view v-if="state" :kind="state.kind" :title="state.title" :message="state.message" :action="state.action" @action="state.run?.()" />
    <tl-state-view v-else-if="!device" kind="empty" :title="t('space.device.gone')" />
    <template v-else>
      <device-info :device="device" :gateway="gateway" />

      <tl-card v-if="check('edit') !== 'hidden'">
        <tl-list-row :title="t('space.device.edit')" navigates @press="whenGranted(check('edit'), () => openSpacePage('device-form', { id, device: deviceId }))">
          <template #leading>
            <view class="i-tl-edit text-2xl text-brand" />
          </template>
          <template #trailing>
            <view v-if="check('edit') !== 'granted'" class="i-tl-lock text-tertiary" />
          </template>
        </tl-list-row>
      </tl-card>
      <tl-button v-if="favorite !== undefined" :text="favorite ? t('favorite.remove') : t('favorite.add')" variant="secondary" @press="toggle" />

      <view v-if="showsChildren">
        <section-title :title="t('space.device.children')" />
        <tl-card v-if="childrenState">
          <tl-state-view :kind="childrenState.kind" :message="childrenState.message" :action="childrenState.action" @action="childrenState.run?.()" />
        </tl-card>
        <view v-else-if="!children?.length" class="px-1 text-sm text-secondary">{{ t('space.device.children.empty') }}</view>
        <device-list v-else :devices="children" @open="openSpacePage('device', { id, device: $event })" />
      </view>

      <tl-card v-if="device.followsGateway" tone="tint">
        <view class="flex items-center gap-3 p-4 text-sm text-primary">
          <view class="i-tl-info shrink-0 text-xl text-brand" />
          <text class="min-w-0 flex-1">{{ t('space.device.followsGateway') }}</text>
        </view>
      </tl-card>
      <tl-button v-else-if="check('unbind-device') !== 'hidden'" :text="t('space.device.unbind')" variant="danger" @press="whenGranted(check('unbind-device'), unbindDevice)" />
    </template>
  </view>
</template>
