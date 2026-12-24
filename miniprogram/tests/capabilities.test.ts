import { beforeEach, expect, it, vi } from 'vitest'
import { installLog } from '@/core/log'
import { push } from '@/platform/push'
import { valueOf } from '@/ui/capability'

const platform = vi.hoisted(() => ({ name: undefined as string | undefined, code: vi.fn() }))
vi.mock('@/platform/login', () => ({ loginProvider: () => platform.name, requestLoginCode: platform.code }))

const uni = { openLocation: vi.fn(), showToast: vi.fn() }
vi.stubGlobal('uni', uni)
const toasts = () => uni.showToast.mock.calls.map(([{ title }]) => title)

/** 平台在创建时就定下来，所以每次重新加载 */
async function load(name: string | undefined) {
  platform.name = name
  vi.resetModules()
  return (await import('@/capabilities')).capabilities
}

beforeEach(() => vi.clearAllMocks())

it('没有接入的能力不显示入口，调用时明确返回不支持', async () => {
  const { bluetooth, media, voice, wechat, map } = await load(undefined)
  expect([bluetooth, media, voice, wechat, map].map(({ available }) => available)).toEqual([false, false, false, false, false])
  const results = await Promise.all([
    bluetooth.scan([], () => undefined),
    bluetooth.connect('1'),
    media.play(''),
    media.capture(),
    voice.record(),
    voice.recognize(() => undefined),
    wechat.authorize(),
    wechat.share({ title: '' }),
    map.open(0, 0, ''),
    push.subscribe('alarm'),
  ])
  bluetooth.stopScan()
  expect([push.available(), new Set(results.map(({ type }) => type))]).toEqual([false, new Set(['unsupported'])])
})

it('微信授权：只有微信小程序可用，分享只能由用户点击', async () => {
  expect((await load('alipay')).wechat.available).toBe(false)
  const { wechat } = await load('weixin')
  platform.code.mockResolvedValueOnce('code')
  expect([wechat.available, await wechat.authorize(), await wechat.share({ title: '' })]).toEqual([true, { type: 'success', value: 'code' }, { type: 'unsupported' }])
})

it('打开地图：带上名称和地址，取消和失败分开，原因只写日志', async () => {
  const logs: string[] = []
  const { map } = await load('alipay')
  installLog((level, tag, message) => logs.push(`${level} ${tag} ${message}`))
  uni.openLocation
    .mockImplementationOnce(({ success }) => success())
    .mockImplementationOnce(({ fail }) => fail({ errMsg: 'openLocation:fail cancel' }))
    .mockImplementationOnce(({ fail }) => fail({ errMsg: 'openLocation:fail invalid' }))
  expect(await map.open(30.5, 104.1, '泵房')).toEqual({ type: 'success', value: undefined })
  expect(uni.openLocation.mock.calls[0]![0]).toMatchObject({ latitude: 30.5, longitude: 104.1, name: '泵房', address: '泵房' })
  expect(await map.open(0, 0, 'a')).toEqual({ type: 'cancelled' })
  expect(await map.open(0, 0, 'a')).toEqual({ type: 'failed', message: '操作没有完成，请重试' })
  installLog(undefined)
})

it('取结果时提示不支持和失败，取消不提示', () => {
  expect(valueOf({ type: 'success', value: 1 })).toBe(1)
  expect([valueOf({ type: 'cancelled' }), valueOf({ type: 'unsupported' }), valueOf({ type: 'failed', message: '坏了' })]).toEqual([undefined, undefined, undefined])
  expect(toasts()).toEqual(['当前设备不支持这项功能', '坏了'])
})
