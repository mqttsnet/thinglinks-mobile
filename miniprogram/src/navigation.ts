import type { LocationUrl } from 'virtual:uni-pages'
import { onLoad } from '@dcloudio/uni-app'
import { ref, watch } from 'vue'

type NoParams = Record<string, never>

/**
 * 所有页面和打开时要带的参数，新增页面时在这里加一行。
 * 名称就是目录：home 是 pages/home，space/detail 是 pages-space/detail。
 */
interface Pages {
  'home': NoParams
  'devices': NoParams
  'alarms': NoParams
  'me': NoParams
  'account/agreement': { type: 'terms' | 'privacy' }
  'account/bind-mobile': NoParams
  'account/join-tenant': NoParams
  'account/sign-in': NoParams
  'account/tenants': NoParams
  'account/update': NoParams
  'space/bind': { id: string }
  'space/detail': { id: string }
  'space/device': { id: string, device: string }
  'space/device-form': { id: string, device: string }
  'space/favorites': { id: string }
  /** 没有编号时是创建 */
  'space/form': { id?: string }
  'space/invite': { id: string }
  'space/join': NoParams
  'space/list': NoParams
  'space/members': { id: string }
  'space/preview': NoParams
  'space/room': { id: string, room: string }
  'space/rooms': { id: string }
  'space/transfer': { id: string }
}

type UrlOf<Page extends string> = Page extends `${infer Group}/${infer Name}` ? `/pages-${Group}/${Name}/index` : `/pages/${Page}/index`

/** 目录里没有的页面会被去掉，用到它的地方类型检查不通过 */
export type PageName = { [Page in keyof Pages]: UrlOf<Page> extends LocationUrl | SwitchTabOptions['url'] ? Page : never }[keyof Pages]

type ParamsOf<Page extends PageName> = NoParams extends Pages[Page] ? [params?: Pages[Page]] : [params: Pages[Page]]

/** 有的平台把地址里的参数解码后才交给页面，有的不解码。编码成两种情况都一样的文字，读的时候再还原 */
const encode = (value: string) => encodeURIComponent(value).replace(/~/g, '%7E').replace(/%/g, '~')
const decode = (value: string) => decodeURIComponent(value.replace(/~/g, '%'))

const isTab = (page: PageName) => !page.includes('/')

function urlOf(page: PageName, params: Record<string, string | undefined> = {}) {
  const query = Object.entries(params).flatMap(([name, value]) => value === undefined ? [] : [`${name}=${encode(value)}`]).join('&')
  return `/${isTab(page) ? `pages/${page}` : `pages-${page}`}/index${query && `?${query}`}`
}

/** 打开页面。打开标签页时会关掉其他页面 */
export async function navigate<Page extends PageName>(page: Page, ...[params]: ParamsOf<Page>) {
  const url = urlOf(page, params)
  await (isTab(page) ? uni.switchTab({ url }) : uni.navigateTo({ url }))
}

/** 换掉当前页面，返回时不会再看到它 */
export async function redirect<Page extends PageName>(page: Page, ...[params]: ParamsOf<Page>) {
  await uni.redirectTo({ url: urlOf(page, params) })
}

/** 关掉所有页面再打开，不能返回 */
export async function relaunch<Page extends PageName>(page: Page, ...[params]: ParamsOf<Page>) {
  await uni.reLaunch({ url: urlOf(page, params) })
}

/** 正在显示的是不是这个页面 */
export function isShowing(page: PageName) {
  const pages = getCurrentPages()
  return `/${pages[pages.length - 1]?.route}` === urlOf(page)
}

/** 打开这个页面时带的参数，名称和类型与 navigate 一致。页面加载前是 undefined */
export function usePageParams<Page extends PageName>() {
  const params = ref<Partial<Pages[Page]>>()
  onLoad((query) => {
    params.value = Object.fromEntries(Object.entries(query ?? {}).map(([name, value]) => [name, decode(value)])) as Partial<Pages[Page]>
  })
  return params
}

/** 导航栏的标题要等内容取到才知道，或者会变化时用 */
export function usePageTitle(title: () => string | undefined) {
  watch(title, (value) => { if (value) uni.setNavigationBarTitle({ title: value }) }, { immediate: true })
}
