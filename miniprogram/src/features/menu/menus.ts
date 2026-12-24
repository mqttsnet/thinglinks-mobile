import type { AppResource } from '@/core/generated/app-resources'
import { APP_MENUS } from '@/core/generated/app-resources'

/** 平台“应用资源”里配置的一个菜单 */
export interface Menu {
  code: string
  /** App 自带的页面，按它找到要打开哪个；没有时打开 link */
  resource?: AppResource
  /** 管理员改过的名称；没有改过时没有，用自带的翻译 */
  title?: string
  /** 配置的图标名称；没有配置，或者没有这个图标时用自带的 */
  icon?: string
  /** 网页地址，只会是 https */
  link?: string
}

/** 当前用户能看到的菜单，顺序由平台决定。“我的”不在这里：切换企业和退出登录都在那里，不受权限限制 */
export interface Menus {
  /** 标签栏，从左到右 */
  tabs: Menu[]
  /** “我的”里的入口 */
  entries: Menu[]
}

/** 平台返回的菜单，字段名与服务端一致 */
export interface Router {
  code?: string | null
  name?: string | null
  openWith?: string | null
  link?: string | null
  meta?: { title?: string | null, icon?: string | null, hideMenu?: boolean | null } | null
  children?: Router[] | null
}

const WEB = ['02', '03']
const placeOf = (menu: Menu) => APP_MENUS.find(({ code }) => code === menu.code)?.place

/** 隐藏的菜单连同下级一起去掉，其余按显示顺序排成一列 */
const visible = (router: Router): Router[] => router.meta?.hideMenu ? [] : [router, ...(router.children ?? []).flatMap(visible)]

function menuOf({ code, name, openWith, link, meta }: Router, codes: readonly string[]): Menu | undefined {
  if (!code) return undefined
  const title = (meta?.title ?? name)?.trim() || undefined
  const icon = meta?.icon?.trim() || undefined
  const own = APP_MENUS.find(menu => menu.code === code)
  if (own) return codes.includes(code) ? { code, resource: own.code, title: title === own.name ? undefined : title, icon } : undefined
  // 其余的可能来自更新的版本，这个版本打不开
  return title && WEB.includes(openWith ?? '') && link?.startsWith('https://') ? { code, title, icon, link } : undefined
}

/**
 * 对应共享逻辑的 menusOf，规则由 contracts/cases/menus.json 约束。
 * @param routers 平台的菜单配置，没有取到时是 undefined，这时用自带的顺序
 * @param codes 有权限的资源编码
 */
export function menusOf(routers: readonly Router[] | undefined, codes: readonly string[]): Menus {
  const menus: Menu[] = routers
    ? routers.flatMap(visible).flatMap(router => menuOf(router, codes) ?? [])
    : APP_MENUS.filter(({ code }) => codes.includes(code)).map(({ code }) => ({ code, resource: code }))
  const unique = menus.filter((menu, index) => menus.findIndex(({ code }) => code === menu.code) === index)
  return { tabs: unique.filter(menu => placeOf(menu) === 'tab'), entries: unique.filter(menu => placeOf(menu) !== 'tab') }
}
