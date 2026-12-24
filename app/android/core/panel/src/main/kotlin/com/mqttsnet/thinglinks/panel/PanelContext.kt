package com.mqttsnet.thinglinks.panel

import com.mqttsnet.thinglinks.core.log.Log
import com.mqttsnet.thinglinks.feature.panel.Control
import com.mqttsnet.thinglinks.feature.panel.PanelItem
import com.mqttsnet.thinglinks.feature.panel.Property
import com.mqttsnet.thinglinks.feature.panel.control
import com.mqttsnet.thinglinks.feature.panel.validValue

/** 传给面板组件的全部内容。组件只从这里取数据和下发命令，不发请求，不读登录态 */
class PanelContext(
    val item: PanelItem,
    private val properties: Map<String, Property>,
    private val values: Map<String, String>,
    private val controllable: Boolean,
    private val commands: PanelCommands,
) {
    /** 绑定的属性可能已经从物模型里删掉，这时返回 null */
    fun property(slot: String = VALUE): Property? = item.bind[slot]?.let(properties::get)

    /** 没有绑定、没有数据、类型不对时都返回 null，界面显示“—” */
    fun value(slot: String = VALUE): String? = property(slot)?.validValue(values[item.bind[slot]])

    /** 不能操作：没有权限控制，或者绑定的属性只能读。只绑定命令的组件没有属性，只看权限 */
    val readOnly: Boolean = !controllable || (VALUE in item.bind && property().let { it == null || it.control() == Control.READONLY })

    /** 没有配置标题时用属性名称 */
    val title: String? = item.title ?: property()?.run { propertyName?.ifBlank { null } ?: propertyCode }

    fun state(slot: String = VALUE): CommandState? = item.bind[slot]?.let(commands::state)

    /**
     * 写属性时，[command] 是 `服务编码.属性编码`，[params] 是属性编码和新的值；执行命令时，[command] 是 `cmd:服务编码.命令编码`
     */
    fun send(command: String, params: Map<String, String> = emptyMap()) {
        if (readOnly) Log.warn("panel", "只读，没有执行：$command") else commands.run(command, params)
    }

    private companion object {
        const val VALUE = "value"
    }
}
