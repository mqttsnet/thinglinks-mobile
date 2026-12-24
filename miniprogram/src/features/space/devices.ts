import type { SpaceDevice, SpaceRoom } from './service'
import { connectStatusOf } from '@/core/connect-status'

export interface StatusCounts { total: number, online: number, offline: number, unconnected: number }

/** 以后新增的状态只计入总数 */
export function statusCountsOf(devices: Pick<SpaceDevice, 'connectStatus'>[]): StatusCounts {
  const counts: StatusCounts = { total: devices.length, online: 0, offline: 0, unconnected: 0 }
  for (const { connectStatus } of devices) {
    const status = connectStatusOf(connectStatus)
    if (status !== 'unknown') counts[status]++
  }
  return counts
}

export interface RoomDevices<Device> { room: SpaceRoom, devices: Device[] }

/** 每个房间里的设备，按房间的顺序，包括空房间。unassigned 是没有分配的，或者房间已经被删掉的 */
export function devicesByRoom<Device extends Pick<SpaceDevice, 'roomId'>>(rooms: SpaceRoom[], devices: Device[]): { rooms: RoomDevices<Device>[], unassigned: Device[] } {
  return {
    rooms: rooms.map(room => ({ room, devices: devices.filter(({ roomId }) => roomId === room.id) })),
    unassigned: devices.filter(({ roomId }) => !rooms.some(({ id }) => id === roomId)),
  }
}
