import type { BindableDevice, SpaceSummary } from '@/features/space/service'
import { expect, it } from 'vitest'
import { moveItem } from '@/core/reorder'
import { mergePages, nextBindablePage } from '@/features/space/bindable'
import { deviceOfParam, devicesByRoom, statusCountsOf } from '@/features/space/devices'
import { homeMenuOf, homeSpaceOf } from '@/features/space/home-space'
import { isInvitationExpired } from '@/features/space/invitation-expiry'
import { scanFailureOf } from '@/platform/scan'

const spaces = (count: number) => Array.from({ length: count }, (_, index): SpaceSummary => ({ id: `${index + 1}`, spaceName: `空间${index + 1}`, memberCount: 1, deviceCount: 0 }))

it('首页显示选过的空间，没有选过或者已经不在列表里时用第一个', () => {
  expect(homeSpaceOf(spaces(3), '2')?.id).toBe('2')
  expect(homeSpaceOf(spaces(3), undefined)?.id).toBe('1')
  expect(homeSpaceOf(spaces(3), '9')?.id).toBe('1')
  expect(homeSpaceOf([], '2')).toBeUndefined()
})

it('首页菜单最多 6 项，放不下时只列前 4 个空间', () => {
  const textsOf = (count: number, canManage: boolean) => homeMenuOf(spaces(count), '2', canManage).map(({ text }) => text)
  expect(textsOf(2, true)).toEqual(['空间1', '✓ 空间2', '管理空间', '切换企业'])
  expect(textsOf(4, true)).toHaveLength(6)
  expect(textsOf(5, true)).toEqual(['空间1', '✓ 空间2', '空间3', '空间4', '全部空间', '切换企业'])
  expect(textsOf(5, false)).toEqual(['空间1', '✓ 空间2', '空间3', '空间4', '空间5', '切换企业'])
  expect(textsOf(9, false)).toHaveLength(6)
})

it('设备按房间分组，房间被删掉的算没有分配', () => {
  const device = (id: string, roomId?: string | null) => ({ deviceIdentification: id, roomId })
  const { rooms, unassigned } = devicesByRoom([{ id: 'b', roomName: '泵房' }, { id: 'a', roomName: '温室' }], [device('1', 'a'), device('2', null), device('3', 'b'), device('4', 'a'), device('5', 'gone')])
  expect(rooms.map(({ room, devices }) => [room.roomName, devices.map(item => item.deviceIdentification)])).toEqual([['泵房', ['3']], ['温室', ['1', '4']]])
  expect(unassigned.map(item => item.deviceIdentification)).toEqual(['2', '5'])
})

it('按连接状态计数，不认识的状态只算进总数', () => {
  expect(statusCountsOf([1, 1, 2, 0, 9, null].map(connectStatus => ({ connectStatus })))).toEqual({ total: 6, online: 2, offline: 1, unconnected: 1 })
})

it('页面参数不管有没有解码都能找到设备', () => {
  const devices = [{ deviceIdentification: '100%' }, { deviceIdentification: '1 号/泵' }]
  expect(deviceOfParam(devices, '1 号/泵')).toBe(devices[1])
  expect(deviceOfParam(devices, encodeURIComponent('1 号/泵'))).toBe(devices[1])
  expect(deviceOfParam(devices, encodeURIComponent('100%'))).toBe(devices[0])
  expect(deviceOfParam(devices, undefined)).toBeUndefined()
})

it('到了所选时长邀请就失效', () => {
  expect(isInvitationExpired(1_000, 30, 1_000 + 30 * 60_000 - 1)).toBe(false)
  expect(isInvitationExpired(1_000, 30, 1_000 + 30 * 60_000)).toBe(true)
})

it('调整顺序时其他项依次顺延，超出范围不变', () => {
  const list = ['a', 'b', 'c']
  expect(moveItem(list, 2, 0)).toEqual(['c', 'a', 'b'])
  expect(moveItem(list, 0, 1)).toEqual(['b', 'a', 'c'])
  expect(moveItem(list, 0, -1)).toEqual(list)
  expect(moveItem(list, 2, 3)).toEqual(list)
  expect(list).toEqual(['a', 'b', 'c'])
})

const page = (from: number, count: number): BindableDevice[] => Array.from({ length: count }, (_, index) => ({ deviceIdentification: `d${from + index}` }))

it('绑定过几台以后，下一页不会漏掉往前补的设备', () => {
  expect(nextBindablePage([page(1, 20)], new Set())).toBe(2)
  // 绑定了 3 台，服务端的第 1 页变成 d4 到 d23
  expect(nextBindablePage([page(1, 20)], new Set(['d1', 'd2', 'd3']))).toBe(1)
  const pages = [page(1, 20), page(4, 20)]
  expect(mergePages(pages).map(({ deviceIdentification }) => deviceIdentification)).toEqual(page(1, 23).map(({ deviceIdentification }) => deviceIdentification))
  expect(nextBindablePage(pages, new Set(['d1', 'd2', 'd3']))).toBe(2)
})

it.each([
  [{ errMsg: 'scanCode:fail cancel' }, 'cancelled'],
  [{ error: 10, errorMessage: '用户取消' }, 'cancelled'],
  [{ errMsg: 'scanCode:fail auth deny' }, 'denied'],
  [{ errMsg: 'scanCode:fail system auth deny' }, 'system-denied'],
  [{ errMsg: 'scanCode:fail system permission denied' }, 'system-denied'],
  [{ errMsg: 'scanCode:fail method \'uni.scanCode\' not supported' }, 'unsupported'],
  [{ errMsg: 'scanCode:fail api scope is not declared in the privacy agreement' }, 'unsupported'],
  [undefined, 'unsupported'],
])('扫码失败的原因：%j', (error, failure) => expect(scanFailureOf(error)).toBe(failure))
