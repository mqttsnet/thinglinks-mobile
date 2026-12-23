import type { PermissionStatus, SystemPermission } from '@/platform/permission'
import { onMounted, onUnmounted, ref } from 'vue'
import { permissions } from '@/platform/permission'

/** 查询、申请、去设置，回来后自动重新查询 */
export function usePermissionGate(permission: SystemPermission) {
  /** 还没有查到时是 undefined */
  const status = ref<PermissionStatus>()
  const check = async () => { status.value = await permissions.status(permission) }

  async function resolve() {
    if (status.value !== 'blocked') return void (status.value = await permissions.request(permission))
    await permissions.openSettings(permission)
    await check()
  }

  onMounted(() => {
    check()
    // 从手机系统的设置回来时，小程序会重新显示
    uni.onAppShow(check)
  })
  onUnmounted(() => uni.offAppShow(check))

  return { status, resolve }
}
