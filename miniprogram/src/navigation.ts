import type { LocationUrl } from 'virtual:uni-pages'
import { onHide, onLoad, onShow } from '@dcloudio/uni-app'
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
  'account/about': NoParams
  'account/agreement': { type: 'terms' | 'privacy' }
  'account/bind-mobile': NoParams
  'account/join-tenant': NoParams
  'account/license': { name: string }
  'account/licenses': NoParams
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

/** 标签页，名称里没有斜杠 */
export type TabPage = Exclude<PageName, `${string}/${string}`>
export type PageWithoutParams = { [Page in PageName]: NoParams extends Pages[Page] ? Page : never }[PageName]

type ParamsOf<Page extends PageName> = NoParams extends Pages[Page] ? [params?: Pages[Page]] : [params: Pages[Page]]

/** 有的平台把地址里的参数解码后才交给页面，有的不解码。编码成两种情况都一样的文字，读的时候再还原 */
const encode = (value: string) => encodeURIComponent(value).replace(/~/g, '%7E').replace(/%/g, '~')
const decode = (value: string) => decodeURIComponent(value.replace(/~/g, '%'))

const isTab = (page: PageName): page is TabPage => !page.includes('/')

function urlOf(page: PageName, params: Record<string, string | undefined> = {}) {
  const query = Object.entries(params).flatMap(([name, value]) => value === undefined ? [] : [`${name}=${encode(value)}`]).join('&')
  return `/${isTab(page) ? `pages/${page}` : `pages-${page}`}/index${query && `?${query}`}`
}

let switching: Promise<unknown> = Promise.resolve()

/** 等正在进行的标签切换完成。在那之前打开页面，会被它一起关掉 */
export async function tabSettled() {
  await switching.catch(() => undefined)
}

/** 打开页面。打开标签页时会关掉其他页面 */
export async function navigate<Page extends PageName>(page: Page, ...[params]: ParamsOf<Page>) {
  const url = urlOf(page, params)
  if (!isTab(page)) return void await uni.navigateTo({ url })
  switching = Promise.resolve(uni.switchTab({ url }))
  await switching
}

/** 换掉当前页面，返回时不会再看到它 */
export async function redirect<Page extends PageName>(page: Page, ...[params]: ParamsOf<Page>) {
  await uni.redirectTo({ url: urlOf(page, params) })
}

/** 关掉所有页面再打开，不能返回 */
export async function relaunch<Page extends PageName>(page: Page, ...[params]: ParamsOf<Page>) {
  await uni.reLaunch({ url: urlOf(page, params) })
}

/** 正在看哪个标签。上面还有别的页面时是 undefined */
export function shownTab(): TabPage | undefined {
  const [page, ...above] = getCurrentPages()
  return above.length ? undefined : /^pages\/(\w+)\//.exec(page?.route ?? '')?.[1] as TabPage | undefined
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

/** 导航栏的标题，切换语言后跟着变。平台的接口只能改正在显示的页面，所以在后台时不改，回来时再改 */
export function usePageTitle(title: () => string | undefined) {
  const shown = ref(false)
  onShow(() => { shown.value = true })
  onHide(() => { shown.value = false })
  watch(() => shown.value ? title() : undefined, (value) => { if (value) uni.setNavigationBarTitle({ title: value }) })
}
