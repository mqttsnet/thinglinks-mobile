import type { AppResource } from '@/core/generated/app-resources'
import type { TabPage } from '@/navigation'
import type { LoadState } from '@/ui/load-state'
import { onShow } from '@dcloudio/uni-app'
import { computed } from 'vue'
import { useMenuPages } from '@/app/menu-pages'
import { useAccessState } from '@/features/access/access-state'
import { usePageTitle } from '@/navigation'
import { hideNativeTabBar } from '@/platform/tab-bar'

/** 标签页共用：标题跟着菜单的名称，被收回时回到第一个标签。“我的”不传 resource */
export function useTabPage(page: TabPage, ...resource: AppResource[]) {
  const menus = useMenuPages()
  usePageTitle(() => menus.titleOf(page))
  onShow(() => {
    hideNativeTabBar()
    menus.leaveWithdrawn()
  })

  const { state, access, refresh } = useAccessState(...resource)
  /** 被收回以后马上会离开，不用再说明没有权限 */
  const shown = computed((): LoadState | undefined => menus.titleOf(page) ? state.value : { kind: 'loading' })
  return { state: shown, access, refresh }
}
