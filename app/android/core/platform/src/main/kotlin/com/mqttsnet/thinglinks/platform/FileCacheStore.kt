package com.mqttsnet.thinglinks.platform

import com.mqttsnet.thinglinks.core.data.CacheStore
import com.mqttsnet.thinglinks.core.log.Log
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * 一个键一个文件。读写失败当作没有缓存，不影响使用。
 *
 * @param directory 放在 `cacheDir` 里面，系统空间不够时会清理，也不会备份。不能放别的文件，清空时会全部删掉
 */
class FileCacheStore(private val directory: File) : CacheStore {
    override fun read(key: String): String? = attempt("读取") { fileOf(key).takeIf { it.exists() }?.readText() }

    override fun write(key: String, value: String?) {
        val file = fileOf(key)
        val saved = value != null && attempt("写入") {
            directory.mkdirs()
            // 写到一半被系统结束时，不能留下半份内容
            val partial = File(directory, "${file.name}.part")
            partial.writeText(value)
            partial.renameTo(file)
        } == true
        // 没有写成功时，旧的内容也不能再用
        if (!saved) file.delete()
    }

    override fun clear() {
        directory.deleteRecursively()
    }

    private fun <T> attempt(action: String, block: () -> T): T? = try {
        block()
    } catch (error: IOException) {
        Log.info("cache", "${action}缓存失败：${error.message}")
        null
    }

    /** 键名里有斜杠，还可能很长，直接当文件名会跑到别的目录或者写不进去 */
    private fun fileOf(key: String) = File(directory, MessageDigest.getInstance("SHA-256").digest(key.encodeToByteArray()).joinToString("") { "%02x".format(it) })
}
