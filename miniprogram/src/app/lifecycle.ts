import { onAppHide, onAppShow } from '@dcloudio/uni-app'
import { focusManager } from '@tanstack/vue-query'
import { watch } from 'vue'
import { log } from '@/core/log'
import { parseLaunchLink } from '@/features/open/open-target'
import { usePendingTarget } from '@/features/open/pending-target'
import { useThingLinks } from '@/thinglinks'
import { startup } from './startup'
import { versionWatch } from './version'

/** 从启动参数里取链接。没有同意隐私政策或者没有登录时先留着，之后自动继续 */
export function createLinkReceiver(offer: ReturnType<typeof usePendingTarget>['offer']) {
  let handled: string | undefined
  return (link: string | undefined) => {
    // 从后台回来时，有的平台会再给一次上次的参数
    if (!link || link === handled) return
    handled = link
    const target = parseLaunchLink(link)
    if (target) offer(target)
    // 不记原文，里面可能有编号
    else log.info('link', '收到不认识的链接')
  }
}

/** 前后台切换时要做的事，在 App.vue 里调用 */
export function watchAppLifecycle() {
  const { realtime } = useThingLinks()
  const receive = createLinkReceiver(usePendingTarget().offer)
  let stopRealtime: (() => void) | undefined

  // 启动时也会触发
  onAppShow((options) => {
    focusManager.setFocused(true)
    stopRealtime?.()
    stopRealtime = realtime.run()
    if (startup.consented.value) versionWatch.onForeground()
    receive(options?.query?.link)
  })
  // 同意之前不发请求，刚同意时补上
  watch(startup.consented, consented => consented && versionWatch.onForeground())
  onAppHide(() => {
    focusManager.setFocused(false)
    stopRealtime?.()
    stopRealtime = undefined
  })
}
