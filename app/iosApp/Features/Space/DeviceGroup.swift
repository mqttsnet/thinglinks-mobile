@preconcurrency import Shared

/// 同一个房间里的设备
struct DeviceGroup: Identifiable {
    /// 没有分配房间时为 nil
    let room: SpaceRoom?
    let devices: [SpaceDevice]

    var id: String { room?.id ?? "" }

    /// 按房间的顺序分组，不列出空房间。没有分配的、房间已经删除的放在最后
    static func group(_ devices: [SpaceDevice], by rooms: [SpaceRoom]) -> [DeviceGroup] {
        let known = Set(rooms.map(\.id))
        let grouped = Dictionary(grouping: devices) { device in device.roomId.flatMap { known.contains($0) ? $0 : nil } }
        return (rooms.map(Optional.some) + [nil]).compactMap { room in
            grouped[room?.id].map { DeviceGroup(room: room, devices: $0) }
        }
    }
}

extension [SpaceDevice] {
    var onlineCount: Int { count { $0.connectStatus == .online } }
}
