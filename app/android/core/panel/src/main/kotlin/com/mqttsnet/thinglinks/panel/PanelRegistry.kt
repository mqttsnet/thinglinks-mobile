package com.mqttsnet.thinglinks.panel

import androidx.compose.runtime.Composable
import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.panel.components.TLPanelRead
import com.mqttsnet.thinglinks.panel.components.TLPanelSection
import com.mqttsnet.thinglinks.panel.components.TLPanelSwitch

/**
 * 按类型登记面板组件。新增组件在 [standard] 里登记，应用也可以在启动时登记自己的：
 * `PanelRegistry.standard.register("my-chart") { MyChart(it) }`
 */
class PanelRegistry {
    private val components = mutableMapOf<String, @Composable (PanelContext) -> Unit>()

    val types: Set<String> get() = components.keys.toSet()

    /**
     * 同一个类型只有第一次登记有效，避免不小心换掉已有的组件。
     *
     * @param content 半宽的组件不能用 `LazyColumn`、`BoxWithConstraints`，同一行要先量高度才能对齐，它们量不出来会崩溃
     */
    fun register(type: String, content: @Composable (PanelContext) -> Unit) {
        if (type in components) return Log.warn("panel", "重复登记：$type")
        components[type] = content
    }

    @Composable
    internal fun Content(context: PanelContext) {
        components[context.item.type]?.invoke(context)
    }

    companion object {
        val standard = PanelRegistry().apply {
            register("read") { TLPanelRead(it) }
            register("switch") { TLPanelSwitch(it) }
            register("section") { TLPanelSection(it) }
        }
    }
}
