import { log } from '@/core/log'
import { loginProvider } from './login'

/** 名称和 iOS、安卓一致 */
export type SystemPermission = 'camera' | 'photos' | 'location' | 'microphone' | 'bluetooth' | 'notifications'

/**
 * - limited：只给了一部分，例如模糊定位
 * - denied：还没有给，可以申请
 * - blocked：用户拒绝过，再申请也不会弹窗，只能去设置打开
 * - unsupported：平台没有这项权限，或者还没有声明要用
 */
export type PermissionStatus = 'granted' | 'limited' | 'denied' | 'blocked' | 'unsupported'

/**
 * 现在真正用到的权限。没有写在这里的一律返回 unsupported，避免用不到的权限影响审核。
 * 用到新的权限时先加到这里，再按平台补上：
 * - 微信：后台的《用户隐私保护指引》；位置还要在 manifest.config.ts 的 mp-weixin 里加 permission 和 requiredPrivateInfos
 * - 支付宝、抖音：开放平台后台里对应的能力和隐私说明
 */
const DECLARED: readonly SystemPermission[] = ['camera']

/** 各平台的权限名称，没有写的就是不支持。消息通知在小程序里是按模板订阅的，不是系统权限 */
const SCOPES: Record<string, Partial<Record<SystemPermission, string>>> = {
  weixin: { camera: 'scope.camera', photos: 'scope.writePhotosAlbum', location: 'scope.userLocation', microphone: 'scope.record', bluetooth: 'scope.bluetooth' },
  alipay: { camera: 'camera', photos: 'album', location: 'location' },
  toutiao: { camera: 'scope.camera', photos: 'scope.album', location: 'scope.userLocation', microphone: 'scope.record' },
}

/** 手机系统有没有允许宿主 App 使用 */
const SYSTEM_KEYS = {
  camera: 'cameraAuthorized',
  photos: 'albumAuthorized',
  location: 'locationAuthorized',
  microphone: 'microphoneAuthorized',
  bluetooth: 'bluetoothAuthorized',
  notifications: 'notificationAuthorized',
} as const

function scopeOf(permission: SystemPermission) {
  const scope = DECLARED.includes(permission) ? SCOPES[loginProvider() ?? '']?.[permission] : undefined
  if (!scope) log.warn('permission', `没有声明或不支持：${permission}`)
  return scope
}

// 低版本基础库没有这个接口
const systemSetting = () => typeof uni.getAppAuthorizeSetting === 'function' ? uni.getAppAuthorizeSetting() : undefined
const isDeniedBySystem = (permission: SystemPermission) => systemSetting()?.[SYSTEM_KEYS[permission]] === 'denied'

async function statusOf(permission: SystemPermission, scope: string): Promise<PermissionStatus> {
  if (isDeniedBySystem(permission)) return 'blocked'
  const { authSetting } = await uni.getSetting({})
  const allowed = (authSetting as unknown as Record<string, boolean | undefined>)[scope]
  // 没有问过时没有这一项，拒绝过才是 false
  if (!allowed) return allowed === false ? 'blocked' : 'denied'
  return permission === 'location' && systemSetting()?.locationReducedAccuracy ? 'limited' : 'granted'
}

/** 平台接口失败时当作还没有给，用户可以再试 */
async function safely(permission: SystemPermission, task: () => Promise<PermissionStatus>) {
  try {
    return await task()
  }
  catch (error) {
    log.warn('permission', `查询或申请失败：${permission}`, error)
    return 'denied'
  }
}

/** 系统权限的统一入口。只在用到时申请，不在启动时一次问完 */
export const permissions = {
  async status(permission: SystemPermission): Promise<PermissionStatus> {
    const scope = scopeOf(permission)
    return scope ? safely(permission, () => statusOf(permission, scope)) : 'unsupported'
  },

  /** 可以申请时弹出平台的询问，返回最后的结果 */
  async request(permission: SystemPermission): Promise<PermissionStatus> {
    const scope = scopeOf(permission)
    if (!scope) return 'unsupported'
    return safely(permission, async () => {
      const current = await statusOf(permission, scope)
      if (current !== 'denied') return current
      // 支付宝没有单独申请的接口，真正调用功能时才询问，所以先放行。用户拒绝后再查就是 blocked
      if (loginProvider() === 'alipay') return 'granted'
      // 用户拒绝也会失败，以重新查到的结果为准
      await uni.authorize({ scope }).catch((error: unknown) => log.info('permission', `没有允许：${permission}，${JSON.stringify(error)}`))
      return statusOf(permission, scope)
    })
  },

  /**
   * 打开能允许这项权限的设置页，用户回来后才返回。
   * @param bySystem 是手机系统没有允许宿主 App，还是在小程序里拒绝的，两种要去不同的设置页
   */
  async openSettings(permission: SystemPermission, bySystem = isDeniedBySystem(permission)) {
    try {
      if (bySystem && typeof uni.openAppAuthorizeSetting === 'function') await uni.openAppAuthorizeSetting({})
      else await uni.openSetting({})
    }
    catch (error) {
      log.warn('permission', '没有打开设置页', error)
    }
  },
}
