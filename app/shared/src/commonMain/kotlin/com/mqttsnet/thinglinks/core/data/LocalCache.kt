package com.mqttsnet.thinglinks.core.data

import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.core.session.Session
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

/** 缓存写到哪里，由两端实现。要放在系统可以清理、不会备份到云端的目录 */
public interface CacheStore {
    public fun read(key: String): String?

    /** 传入 null 表示删除 */
    public fun write(key: String, value: String?)
    public fun clear()
}

/**
 * 断网时还能看到上次的内容。每家企业分开存；退出登录、登录过期时全部清掉，所以不会留给下一个登录的人。
 * 没有登录或者没有企业时不读也不写。
 */
public class LocalCache internal constructor(private val store: CacheStore?, session: Session?) {
    private var tenantId = session?.tenantId

    init {
        // 上次退出时可能没来得及清完
        if (session == null) store?.clear()
    }

    internal fun onSession(session: Session?) {
        if (session == null) store?.clear()
        tenantId = session?.tenantId
    }

    internal fun <T> read(name: String, serializer: KSerializer<T>): T? {
        val key = keyOf(name) ?: return null
        val text = store?.read(key) ?: return null
        return try {
            json.decodeFromString(serializer, text)
        } catch (error: IllegalArgumentException) {
            // 升级后格式变了
            Log.info("cache", "丢弃看不懂的缓存：$name")
            store.write(key, null)
            null
        }
    }

    internal fun <T> write(name: String, serializer: KSerializer<T>, value: T) {
        store?.write(keyOf(name) ?: return, json.encodeToString(serializer, value))
    }

    /** 取最新的，成功后存起来。[tenantId] 在等待时变了就不存，避免存到别的企业 */
    internal suspend fun <T> refresh(name: String, serializer: KSerializer<T>, fetch: suspend () -> T): T {
        val before = tenantId
        return fetch().also { if (tenantId == before) write(name, serializer, it) }
    }

    private fun keyOf(name: String) = tenantId?.let { "$it/$name" }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
