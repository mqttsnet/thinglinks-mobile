package com.mqttsnet.thinglinks.core.model

/** 设备连接状态。服务端以后新增取值时落到 [UNKNOWN]，旧版 App 不会崩溃。 */
public enum class ConnectStatus {
    UNCONNECTED,
    ONLINE,
    OFFLINE,
    UNKNOWN,
    ;

    public companion object {
        public fun of(value: Int?): ConnectStatus = when (value) {
            0 -> UNCONNECTED
            1 -> ONLINE
            2 -> OFFLINE
            else -> UNKNOWN
        }
    }
}
