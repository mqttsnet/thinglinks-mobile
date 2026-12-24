package com.mqttsnet.thinglinks.panel

import com.mqttsnet.thinglinks.feature.panel.PanelItem
import com.mqttsnet.thinglinks.feature.panel.Panels
import com.mqttsnet.thinglinks.feature.panel.Property
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

/** 面板组件读到的值、标题，以及命令的状态 */
@OptIn(DelicateCoroutinesApi::class)
class PanelTest {
    private val properties = listOf(
        Property("flow", "瞬时流量", "decimal", unit = "m³/h", method = "RE"),
        Property("level", null, "int", "[1,2]", method = "RW"),
        Property("power", "电源", "string", "[ON,OFF]", method = "RW"),
        Property("name", " ", "string", method = "RW"),
    ).associateBy { "s.${it.propertyCode}" }

    private fun item(slot: String?, title: String? = null) = PanelItem("1", "read", title = title, bind = slot?.let { mapOf("value" to it) }.orEmpty())

    private fun commands(scope: CoroutineScope, send: suspend (String, Map<String, String>) -> Unit = { _, _ -> }) = PanelCommands(scope, 60.milliseconds, send)

    private fun context(slot: String?, values: Map<String, String> = emptyMap(), controllable: Boolean = true, title: String? = null, commands: PanelCommands = commands(GlobalScope)) =
        PanelContext(item(slot, title), properties, values, controllable, commands)

    @Test
    fun values() {
        assertEquals("12.5", context("s.flow", mapOf("s.flow" to " 12.5 ")).value())
        listOf("NaN", "Infinity", "abc", "", " ").forEach { assertNull(context("s.flow", mapOf("s.flow" to it)).value(), "数值不对：$it") }
        assertEquals("abc", context("s.name", mapOf("s.name" to "abc")).value())
        assertEquals("1", context("s.level", mapOf("s.level" to "1")).value())
        assertNull(context("s.flow").value(), "没有数据")
        assertNull(context("s.gone", mapOf("s.gone" to "1")).value(), "物模型里已经没有")
        assertNull(context(null).value())
        assertNull(context("s.flow", mapOf("s.flow" to "1")).value("now"), "没有绑定这个槽位")
    }

    @Test
    fun titles() {
        assertEquals("总开关", context("s.power", title = "总开关").title)
        assertEquals("电源", context("s.power").title)
        assertEquals("level", context("s.level").title)
        assertEquals("name", context("s.name").title)
        assertNull(context("s.gone").title)
    }

    @Test
    fun readOnly() = runBlocking {
        assertTrue(context("s.flow").readOnly)
        assertFalse(context("s.power").readOnly)
        assertTrue(context("s.power", controllable = false).readOnly)
        assertTrue(context("s.gone").readOnly)
        assertFalse(context(null).readOnly, "只绑定命令的只看权限")
        var sent = 0
        val commands = commands(this) { _, _ -> sent++ }
        context("s.power", controllable = false, commands = commands).send("s.power", mapOf("power" to "ON"))
        delay(20)
        assertEquals(0, sent, "组件没有禁用也不会下发")
        assertNull(commands.state("s.power"))
    }

    @Test
    fun commandStates() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val sent = mutableListOf<Pair<String, Map<String, String>>>()
        var reply: suspend () -> Unit = { gate.await() }
        val commands = commands(this) { command, params ->
            sent += command to params
            reply()
        }
        val context = context("s.power", commands = commands)
        fun send() = context.send("s.power", mapOf("power" to "ON"))
        commands.reported(mapOf("s.power" to "OFF"))
        send()
        send()
        delay(10)
        assertEquals(listOf("s.power" to mapOf("power" to "ON")), sent.toList(), "没有结果之前不重复下发")
        assertEquals(CommandState.Waiting, context.state())
        commands.reported(mapOf("s.power" to "ON"))
        assertEquals(CommandState.Waiting, context.state(), "还在执行，不清掉")
        gate.complete(Unit)
        delay(10)
        assertEquals(CommandState.Success, context.state())
        commands.reported(mapOf("s.power" to "ON"))
        assertEquals(CommandState.Success, context.state(), "值没有变")
        commands.reported(mapOf("s.power" to "OFF"))
        assertNull(context.state(), "设备上报了新的值")

        reply = { error("拒绝") }
        send()
        delay(10)
        assertEquals(CommandState.Failed, context.state())
        commands.reported(mapOf("s.power" to "ON"))
        assertNull(context.state(), "上报后不再提示失败")
        reply = { throw CancellationException("内部取消") }
        send()
        delay(10)
        assertEquals(CommandState.Failed, context.state(), "不能一直显示正在执行")
        reply = { awaitCancellation() }
        send()
        delay(120)
        assertEquals(CommandState.Timeout, context.state())
        reply = {}
        send()
        delay(10)
        assertEquals(CommandState.Success, context.state(), "超时后可以再试")
        assertNull(context("s.level", commands = commands).state(), "互不影响")
    }

    /** 状态按命令记：绑定同一个属性的一起等待，一个组件里的几条命令各记各的 */
    @Test
    fun statesBelongToCommands() = runBlocking {
        var sent = 0
        val commands = commands(this) { _, _ ->
            sent++
            awaitCancellation()
        }
        val first = context("s.power", commands = commands)
        val second = PanelContext(PanelItem("2", "dial", bind = mapOf("value" to "s.level", "power" to "s.power")), properties, emptyMap(), true, commands)
        first.send("s.power", mapOf("power" to "ON"))
        second.send("s.power", mapOf("power" to "OFF"))
        delay(10)
        assertEquals(1, sent, "另一个组件在等待时，不重复下发")
        assertEquals(CommandState.Waiting, first.state())
        assertEquals(CommandState.Waiting, second.state("power"))
        assertNull(second.state())
        second.send("s.level", mapOf("level" to "1"))
        delay(10)
        assertEquals(CommandState.Waiting, second.state())
        assertEquals(2, sent)
        delay(100)
        commands.reported(mapOf("s.power" to "ON"))
        assertNull(first.state())
        assertNull(second.state("power"))
        assertEquals(CommandState.Timeout, second.state(), "只清上报的那一条")
    }

    @Test
    fun registry() {
        assertEquals(setOf("read", "switch", "section"), PanelRegistry.standard.types)
        val registry = PanelRegistry()
        registry.register("mine") {}
        registry.register("mine") {}
        assertEquals(setOf("mine"), registry.types)
        // 没有登记的换成别的，实在没有的提示更新
        val items = Panels.parse("""{"schema":"tl-panel/1","items":[{"id":"1","type":"gauge","bind":{"value":"s.flow"}},{"id":"2","type":"dial","bind":{"value":"s.power"}},{"id":"3","type":"x"}]}""", "zh-CN")!!
        val layout = Panels.layout(items, PanelRegistry.standard.types, properties)
        assertEquals(listOf("read", "switch"), layout.rows.flatMap { it.items }.map { it.type })
        assertEquals(listOf("3"), layout.outdated.map { it.id })
    }
}
