/** 小程序的新版本由平台在后台下载，下载好以后重启才生效 */
let ready: Promise<boolean> | undefined

const MAX_WAIT = 15_000

/** 开始监听下载结果 */
export function prepareUpdate() {
  ready ??= new Promise((resolve) => {
    // H5 没有
    const manager = typeof uni.getUpdateManager === 'function' ? uni.getUpdateManager() : undefined
    if (!manager) return resolve(false)
    manager.onCheckForUpdate(({ hasUpdate }) => { if (!hasUpdate) resolve(false) })
    manager.onUpdateReady(() => resolve(true))
    manager.onUpdateFailed(() => resolve(false))
  })
  return ready
}

/** 重启到新版本。返回 false 表示还没有下载好 */
export async function applyUpdate() {
  const timeout = new Promise<boolean>(resolve => setTimeout(() => resolve(false), MAX_WAIT))
  if (!await Promise.race([prepareUpdate(), timeout])) return false
  uni.getUpdateManager().applyUpdate()
  return true
}
