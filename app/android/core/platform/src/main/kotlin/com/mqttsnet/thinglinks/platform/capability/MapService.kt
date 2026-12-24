package com.mqttsnet.thinglinks.platform.capability

/** 打开地图应用看位置，不在应用里显示地图，不需要定位权限 */
interface MapService {
    /** 为 false 时页面不显示入口 */
    val available: Boolean

    /** 经纬度用国内地图的坐标系 GCJ-02。设备定位常用 WGS-84，直接传会偏几百米，要由提供数据的一方先转换 */
    suspend fun open(latitude: Double, longitude: Double, name: String): CapabilityResult<Unit>
}
