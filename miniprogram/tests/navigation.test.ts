import { beforeEach, expect, it, vi } from 'vitest'
import { navigate, redirect, relaunch, usePageParams } from '@/navigation'

const page = vi.hoisted(() => ({ onLoad: undefined as unknown as (query?: Record<string, string>) => void }))
vi.mock('@dcloudio/uni-app', () => ({ onLoad: (hook: typeof page.onLoad) => { page.onLoad = hook } }))

const uni = { navigateTo: vi.fn(), switchTab: vi.fn(), redirectTo: vi.fn(), reLaunch: vi.fn() }
vi.stubGlobal('uni', uni)
beforeEach(() => vi.clearAllMocks())

it('标签页和其他页面用不同的接口打开', async () => {
  await navigate('home')
  await navigate('space/form')
  await navigate('space/form', { id: '11' })
  await redirect('space/detail', { id: '11' })
  await relaunch('account/update')
  expect([uni.switchTab, uni.navigateTo, uni.redirectTo, uni.reLaunch].map(({ mock }) => mock.calls.map(([{ url }]) => url))).toEqual([
    ['/pages/home/index'],
    ['/pages-space/form/index', '/pages-space/form/index?id=11'],
    ['/pages-space/detail/index?id=11'],
    ['/pages-account/update/index'],
  ])
})

it('打不开时能知道', async () => {
  uni.navigateTo.mockRejectedValueOnce({ errMsg: 'navigateTo:fail' })
  await expect(navigate('space/join')).rejects.toMatchObject({ errMsg: 'navigateTo:fail' })
})

it.each(['1 号/泵', '100%', 'a%20b', '~&=?#', '普通'])('参数带特殊字符时，平台解码或不解码都能还原：%s', async (device) => {
  await navigate('space/device', { id: '11', device })
  const query = Object.fromEntries((uni.navigateTo.mock.calls[0]![0].url as string).split('?')[1]!.split('&').map(pair => pair.split('=') as [string, string]))
  const params = usePageParams<'space/device'>()
  expect(params.value).toBeUndefined()
  for (const decode of [(value: string) => value, decodeURIComponent]) {
    page.onLoad(Object.fromEntries(Object.entries(query).map(([name, value]) => [name, decode(value)])))
    expect(params.value).toEqual({ id: '11', device })
  }
})

it('页面或参数写错时类型检查不通过', () => {
  const wrong = [
    // @ts-expect-error 没有这个页面
    () => navigate('space/none'),
    // @ts-expect-error 缺少参数
    () => navigate('space/device', { id: '11' }),
    // @ts-expect-error 这个页面不需要参数
    () => navigate('home', { id: '11' }),
  ]
  expect(wrong).toHaveLength(3)
})
