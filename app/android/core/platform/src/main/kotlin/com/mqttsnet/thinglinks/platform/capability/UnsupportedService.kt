package com.mqttsnet.thinglinks.platform.capability

import android.net.Uri
import kotlinx.coroutines.flow.Flow

/** 还没有接入的能力都用它，页面看到 `available` 是 false 就不显示入口 */
object UnsupportedService : WechatService, BluetoothService, MapService, MediaService, VoiceService {
    override val available = false

    override suspend fun authorize(): CapabilityResult<String> = CapabilityResult.Unsupported
    override suspend fun share(content: ShareContent): CapabilityResult<Unit> = CapabilityResult.Unsupported

    override suspend fun scan(serviceIds: List<String>): CapabilityResult<Flow<BluetoothDevice>> = CapabilityResult.Unsupported
    override fun stopScan() = Unit
    override suspend fun connect(id: String): CapabilityResult<BluetoothConnection> = CapabilityResult.Unsupported

    override suspend fun open(latitude: Double, longitude: Double, name: String): CapabilityResult<Unit> = CapabilityResult.Unsupported

    override suspend fun play(url: String): CapabilityResult<Unit> = CapabilityResult.Unsupported
    override suspend fun capture(): CapabilityResult<Uri> = CapabilityResult.Unsupported

    override suspend fun record(): CapabilityResult<VoiceRecording> = CapabilityResult.Unsupported
    override suspend fun recognize(): CapabilityResult<Flow<String>> = CapabilityResult.Unsupported
}
