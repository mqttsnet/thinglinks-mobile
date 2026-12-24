package com.mqttsnet.thinglinks.platform

import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 缓存写坏了或者写不进去，都当作没有缓存 */
class FileCacheStoreTest {
    private val root = File.createTempFile("cache", "").apply {
        delete()
        mkdirs()
    }
    private val directory = File(root, "data")
    private val store = FileCacheStore(directory)

    @AfterTest
    fun clean() {
        root.deleteRecursively()
    }

    @Test
    fun readsAndWrites() {
        assertNull(store.read("7/spaces"))
        store.write("7/spaces", "内容")
        store.write("8/spaces", "别的企业")
        assertEquals("内容", FileCacheStore(directory).read("7/spaces"))
        store.write("7/spaces", "新的")
        assertEquals("新的", store.read("7/spaces"))
        store.write("7/spaces", null)
        assertNull(store.read("7/spaces"))
        assertEquals("别的企业", store.read("8/spaces"))
        store.clear()
        assertNull(store.read("8/spaces"))
        store.write("7/spaces", "清空后还能写")
        assertEquals("清空后还能写", store.read("7/spaces"))
        assertEquals(1, directory.listFiles()!!.size, "不留下临时文件")
    }

    @Test
    fun unsafeNames() {
        val keys = listOf("../../x", "..", ".", "7/空间/详情?id=1&b=*", "a".repeat(5000))
        keys.forEach { store.write(it, it) }
        keys.forEach { assertEquals(it, store.read(it)) }
        assertEquals(keys.size, directory.listFiles()!!.size)
        assertEquals(listOf("data"), root.list()!!.toList(), "不会写到别的目录")
    }

    @Test
    fun failuresMeanNoCache() {
        store.write("7/spaces", "旧的")
        // 写不进去时，旧的也不能再用
        val file = directory.listFiles()!!.single()
        File(directory, file.name + ".part").mkdirs()
        store.write("7/spaces", "新的")
        assertNull(store.read("7/spaces"))
        root.deleteRecursively()
        root.writeText("占住目录")
        store.write("7/spaces", "x")
        assertNull(store.read("7/spaces"))
        store.clear()
    }
}
