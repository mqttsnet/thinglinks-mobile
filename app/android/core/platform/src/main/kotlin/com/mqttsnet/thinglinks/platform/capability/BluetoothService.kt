package com.mqttsnet.thinglinks.platform.capability

import kotlinx.coroutines.flow.Flow

/** 低功耗蓝牙，用来给设备配网。权限由实现通过 `PermissionManager` 申请 */
interface BluetoothService {
    /** 为 false 时页面不显示入口 */
    val available: Boolean

    /** 只找提供这些服务的设备，一直返回到调用 [stopScan] */
    suspend fun scan(serviceIds: List<String>): CapabilityResult<Flow<BluetoothDevice>>
    fun stopScan()
    suspend fun connect(id: String): CapabilityResult<BluetoothConnection>
}

/**
 * @property id 系统给的编号，可能会变，不能当作设备标识
 * @property rssi 信号强度，越接近 0 越强
 */
data class BluetoothDevice(val id: String, val name: String?, val rssi: Int)

interface BluetoothConnection {
    suspend fun read(service: String, characteristic: String): CapabilityResult<ByteArray>
    suspend fun write(data: ByteArray, service: String, characteristic: String): CapabilityResult<Unit>
    fun close()
}
