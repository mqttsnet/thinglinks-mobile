package com.mqttsnet.thinglinks.platform

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.network.HttpConnections
import com.mqttsnet.thinglinks.core.network.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 手机有没有连上网络。整个应用只建一个，一直监听 */
class ConnectivityMonitor(context: Context) : NetworkMonitor {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val mutableOnline = MutableStateFlow(manager.activeNetwork != null)
    override val online: StateFlow<Boolean> = mutableOnline.asStateFlow()

    init {
        try {
            manager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    // 系统在后台线程通知。要在页面刷新之前清掉旧连接
                    HttpConnections.reset()
                    mutableOnline.value = true
                }

                // 在 Wi-Fi 和流量之间切换时，直接收到新网络的 onAvailable，不会先来这里
                override fun onLost(network: Network) {
                    // 断网时打开的页面要马上失败，恢复后才会自动加载
                    HttpConnections.reset()
                    mutableOnline.value = false
                }
            })
        } catch (error: SecurityException) {
            // 部分安卓 11 的系统缺陷。不能自动刷新，其他功能不受影响
            Log.warn("network", "不能监听网络变化", error)
        }
    }
}
