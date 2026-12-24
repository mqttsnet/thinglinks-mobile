package com.mqttsnet.thinglinks.panel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.panel.PanelItem
import com.mqttsnet.thinglinks.feature.panel.Panels
import com.mqttsnet.thinglinks.feature.panel.Property
import com.mqttsnet.thinglinks.strings.R

/**
 * 设备面板，按配置把组件排成两列。放在页面的滚动区域里使用
 *
 * @param properties `服务编码.属性编码` → 物模型属性
 * @param values `服务编码.属性编码` → 最新的值，没有的键表示没有数据
 * @param controllable 当前用户能不能控制这台设备，设备离线时也传 false
 */
@Composable
fun PanelView(
    items: List<PanelItem>,
    properties: Map<String, Property>,
    values: Map<String, String>,
    controllable: Boolean,
    commands: PanelCommands,
    modifier: Modifier = Modifier,
    registry: PanelRegistry = PanelRegistry.standard,
) {
    val layout = remember(items, properties, registry) { Panels.layout(items, registry.types, properties) }
    LaunchedEffect(commands, values) { commands.reported(values) }
    val component = @Composable { item: PanelItem -> registry.Content(PanelContext(item, properties, values, controllable, commands)) }
    Column(modifier, Arrangement.spacedBy(TLSize.space3)) {
        layout.rows.forEach { row ->
            if (row.items.size == 1 || largeText) {
                row.items.forEach { key(it.id) { component(it) } }
            } else {
                // 同一行的卡片一样高
                Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(TLSize.space3)) {
                    row.items.forEach { key(it.id) { Box(Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) { component(it) } } }
                }
            }
        }
        if (layout.outdated.isNotEmpty()) {
            Text(
                stringResource(R.string.panel_outdated, layout.outdated.size),
                Modifier.fillMaxWidth(),
                color = TLTheme.colors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 用户把系统字号调得很大，半宽的卡片放不下 */
internal val largeText: Boolean
    @Composable get() = LocalDensity.current.fontScale >= 1.5f
