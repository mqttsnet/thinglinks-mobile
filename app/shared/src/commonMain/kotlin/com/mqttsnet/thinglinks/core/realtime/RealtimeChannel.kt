package com.mqttsnet.thinglinks.core.realtime

import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.session.Session
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

public data class RealtimeMessage(val topic: String, val content: String)

/** 一条已经连上的连接。[messages] 正常结束或抛出异常都表示断开了 */
public interface RealtimeSocket {
    public val messages: Flow<RealtimeMessage>
    public suspend fun subscribe(topic: String)
    public suspend fun unsubscribe(topic: String)
    public suspend fun close()
}

/** 怎么连接，WebSocket 或 MQTT 都实现它。连不上时抛出异常 */
public interface RealtimeTransport {
    public suspend fun connect(session: Session): RealtimeSocket
}

public enum class RealtimeState {
    /** 没有配置实时通道，页面用定时查询 */
    UNSUPPORTED,

    /** 没有登录，或者没有企业 */
    IDLE,
    CONNECTING,
    CONNECTED,

    /** 断开了，等一会儿自动重连 */
    WAITING,
}

/** 实时数据。断线后自动重连并恢复订阅，切换企业和退出登录时断开。 */
public class RealtimeChannel internal constructor(private val session: StateFlow<Session?>, private val transport: RealtimeTransport?) {
    private val mutableState = MutableStateFlow(if (transport == null) RealtimeState.UNSUPPORTED else RealtimeState.IDLE)

    /** 不是 [RealtimeState.CONNECTED] 时，页面要继续定时查询 */
    public val state: StateFlow<RealtimeState> = mutableState.asStateFlow()
    private val received = MutableSharedFlow<RealtimeMessage>(extraBufferCapacity = 64)

    /** 每个主题有几个页面在看 */
    private val topics = MutableStateFlow<Map<String, Int>>(emptyMap())

    /** 停止收集就取消订阅。没有配置实时通道时一直不发出内容 */
    public fun subscribe(topic: String): Flow<String> = flow {
        topics.update { it + (topic to (it[topic] ?: 0) + 1) }
        try {
            emitAll(received.filter { it.topic == topic }.map { it.content })
        } finally {
            topics.update { all -> if ((all[topic] ?: 0) > 1) all + (topic to all.getValue(topic) - 1) else all - topic }
        }
    }

    /** 根页面运行一次，App 在前台时一直运行，退到后台时取消 */
    @Throws(CancellationException::class)
    public suspend fun run() {
        val transport = transport ?: return awaitCancellation()
        try {
            // 刷新令牌不用重连，只看企业有没有变
            session.map { it?.tenantId }.distinctUntilChanged().collectLatest { tenant ->
                mutableState.value = RealtimeState.IDLE
                if (tenant != null) keepConnected(transport)
            }
        } finally {
            mutableState.value = RealtimeState.IDLE
        }
    }

    private suspend fun keepConnected(transport: RealtimeTransport) {
        var failures = 0
        while (true) {
            mutableState.value = RealtimeState.CONNECTING
            try {
                val socket = transport.connect(session.value ?: return)
                failures = 0
                mutableState.value = RealtimeState.CONNECTED
                serve(socket)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.info("realtime", "连接断开：${error.message}")
            }
            mutableState.value = RealtimeState.WAITING
            delay(reconnectDelay(failures++))
        }
    }

    private suspend fun serve(socket: RealtimeSocket) = try {
        coroutineScope {
            val syncing = launch {
                var subscribed = emptySet<String>()
                topics.map { it.keys }.distinctUntilChanged().collect { wanted ->
                    (wanted - subscribed).forEach { socket.subscribe(it) }
                    (subscribed - wanted).forEach { socket.unsubscribe(it) }
                    subscribed = wanted
                }
            }
            socket.messages.collect(received::emit)
            syncing.cancel()
        }
    } finally {
        socket.close()
    }
}

private val DELAYS = listOf(1, 2, 5, 10, 30)

/** 越连不上等得越久，最多 30 秒 */
internal fun reconnectDelay(failures: Int): Duration = DELAYS[failures.coerceIn(DELAYS.indices)].seconds
