import type { AppResource } from '@/core/generated/app-resources'
import type { MessageKey } from '@/core/i18n'
import type { Menu, Menus } from '@/features/menu/menus'
import type { PageWithoutParams, TabPage } from '@/navigation'
import { defineStore } from 'pinia'
import { computed, watch } from 'vue'
import { APP_MENUS } from '@/core/generated/app-resources'
import { t } from '@/core/i18n'
import { useSession } from '@/core/session'
import { useAccess } from '@/features/access/queries'
import { menusOf } from '@/features/menu/menus'
import { navigate, shownTab } from '@/navigation'
import { useLocalCache } from '@/platform/local-cache'

/** 名称和图标在管理员没有改过时使用 */
interface MenuPage<Page extends PageWithoutParams> { page: Page, icon: string, title: MessageKey }

/** 平台登记的菜单打开哪个页面。新增页面只在这里加一行，标签栏和“我的”里的入口都由菜单生成 */
export const MENU_PAGES: Partial<Record<AppResource, MenuPage<PageWithoutParams>>> = {
  'mobile:home': { page: 'home', icon: 'home', title: 'tab.home' },
  'mobile:device': { page: 'devices', icon: 'devices', title: 'tab.device' },
  'mobile:alarm': { page: 'alarms', icon: 'bell', title: 'tab.alarm' },
  'mobile:space': { page: 'space/list', icon: 'layers', title: 'me.spaces' },
}
/** “我的”不由平台配置：切换企业和退出登录在这里，不受权限限制 */
const ME: MenuPage<TabPage> = { page: 'me', icon: 'user', title: 'tab.me' }

const ICONS = new Set(import.meta.env.VITE_ICONS.split(','))

/** 界面上的一个菜单。icon 是图标的类名 */
export interface MenuItem<Page extends PageWithoutParams = PageWithoutParams> { page: Page, text: string, icon: string }

/** 平台上可以填任意图标名称，这里没有的用自带的 */
const itemOf = <Page extends PageWithoutParams>({ page, icon, title }: MenuPage<Page>, menu?: Menu): MenuItem<Page> =>
  ({ page, text: menu?.title ?? t(title), icon: `i-tl-${menu?.icon && ICONS.has(menu.icon) ? menu.icon : icon}` })

/** 没有登记页面的不显示。网页菜单也不显示：小程序打开网页要先在平台后台配置业务域名 */
const itemsOf = (menus: Menu[]): MenuItem[] => menus.flatMap((menu) => {
  const registered = menu.resource && MENU_PAGES[menu.resource]
  return registered ? [itemOf(registered, menu)] : []
})

const isMenus = (value: unknown): value is Menus => Array.isArray((value as Menus | null)?.tabs) && Array.isArray((value as Menus).entries)

/** 没有登录或者没有企业时，登录和加入企业的入口都在首页 */
const HOME_ONLY = menusOf(undefined, ['mobile:home'])
const ALL = menusOf(undefined, APP_MENUS.map(({ code }) => code))

/** 平台配置的菜单，换成标签栏和“我的”里的入口 */
export const useMenuPages = defineStore('menu-pages', () => {
  const session = useSession()
  const cache = useLocalCache()
  const { data: access } = useAccess()
  watch(access, (value) => { if (value) cache.write('menus', value.menus) })

  /** 权限还没有取到时用上次的，第一次用全部的，标签栏不会先空着再跳出来 */
  const menus = computed(() => {
    if (!session.session?.tenantId) return HOME_ONLY
    return access.value?.menus ?? cache.read('menus', isMenus) ?? ALL
  })
  const tabs = computed((): MenuItem<TabPage>[] => [...itemsOf(menus.value.tabs) as MenuItem<TabPage>[], itemOf(ME)])
  const entries = computed((): MenuItem[] => itemsOf(menus.value.entries))
  /** 菜单的名称，也是打开的页面的标题。菜单里没有这个页面时是 undefined */
  const titleOf = (page: PageWithoutParams) => [...tabs.value, ...entries.value].find(item => item.page === page)?.text

  /** 正在看的标签被收回时，回到第一个标签。上面还有别的页面时先不打断，返回到标签页时再看 */
  function leaveWithdrawn() {
    const shown = shownTab()
    if (shown && !titleOf(shown)) navigate(tabs.value[0]!.page)
  }
  // 同步执行：要打开的目标等标签切换完才打开，见 open-coordinator
  watch(tabs, leaveWithdrawn, { flush: 'sync' })

  return { tabs, entries, titleOf, leaveWithdrawn }
})
