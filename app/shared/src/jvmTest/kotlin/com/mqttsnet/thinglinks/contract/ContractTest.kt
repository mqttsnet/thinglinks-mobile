package com.mqttsnet.thinglinks.contract

import com.mqttsnet.thinglinks.core.model.ConnectStatus
import com.mqttsnet.thinglinks.feature.panel.Property
import com.mqttsnet.thinglinks.feature.panel.control
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** 读取 contracts/cases 里与小程序共用的用例 */
internal inline fun <reified T> contractCases(name: String): List<T> =
    Json.decodeFromString<List<T>>(File(System.getProperty("contracts"), name).readText()).also { assertTrue(it.isNotEmpty()) }

class ContractTest {
    @Serializable
    private data class ControlCase(val name: String, val property: Property, val control: String)

    @Serializable
    private data class StatusCase(val value: Int?, val status: String)

    @Test
    fun thingModel() = contractCases<ControlCase>("thing-model.json").forEach {
        assertEquals(it.control, it.property.control().name.lowercase(), it.name)
    }

    @Test
    fun connectStatus() = contractCases<StatusCase>("connect-status.json").forEach {
        assertEquals(it.status, ConnectStatus.of(it.value).name.lowercase(), "${it.value}")
    }
}
