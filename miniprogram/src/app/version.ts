import type { Update, VersionSource } from '@/features/version/version-checker'
import { appConfig } from '@/config'
import { createVersionChecker } from '@/features/version/version-checker'
import { createVersionWatch } from '@/features/version/version-watch'
import { isShowing, navigate, relaunch } from '@/navigation'
import { prepareUpdate } from '@/platform/update'

const KEY = 'thinglinks.skippedVersion'

/** 服务端还没有接口。接入时换成返回 VersionPolicy 的请求，其他不用改 */
const source: VersionSource | undefined = undefined
// 平台只在启动时通知一次下载结果，所以要提前监听
if (source) prepareUpdate()

function openUpdatePage({ advice }: Update) {
  if (isShowing('account/update')) return
  // 必须更新时关掉其他页面，不能返回
  if (advice === 'required') relaunch('account/update')
  else navigate('account/update')
}

export const versionWatch = createVersionWatch(createVersionChecker({
  current: appConfig.version,
  source,
  skipped: { load: () => uni.getStorageSync(KEY) || undefined, save: version => uni.setStorageSync(KEY, version) },
}), openUpdatePage)
