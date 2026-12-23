package com.mqttsnet.thinglinks.core.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

/** 手机有没有连上网络，由两端实现。连上了也不代表能访问服务端 */
public interface NetworkMonitor {
    public val online: StateFlow<Boolean>
}

/** 断网后恢复时发出，页面用它自动刷新。一开始就有网络时不发出 */
public fun NetworkMonitor.recovered(): Flow<Unit> = online.drop(1).filter { it }.map { }
