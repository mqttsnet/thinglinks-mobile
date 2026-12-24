package com.mqttsnet.thinglinks.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.panel.Panels
import com.mqttsnet.thinglinks.feature.panel.Property
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay

private const val PANEL = """
{"schema":"tl-panel/1","items":[
  {"id":"flow","type":"read","size":"2x2","bind":{"value":"valve.flow"}},
  {"id":"pressure","type":"read","size":"1x1","bind":{"value":"valve.pressure"}},
  {"id":"power","type":"switch","size":"1x1","icon":"settings","title":{"zh-CN":"总开关","en-US":"Power"},"bind":{"value":"valve.power"}},
  {"id":"control","type":"section","title":"回路控制","opt":{"note":"分闸会让整条回路断电，请先确认现场"}},
  {"id":"relay","type":"switch","size":"2x1","icon":"chip","bind":{"value":"valve.relay"}},
  {"id":"replaced","type":"gauge","size":"1x1","title":"不认识的组件换成数值卡","bind":{"value":"valve.pressure"}},
  {"id":"hologram","type":"hologram","title":"没有可以替代的组件"}
]}"""

private val PROPERTIES = listOf(
    Property("flow", "瞬时流量", "decimal", unit = "m³/h", method = "RE"),
    Property("pressure", "管道压力", "decimal", unit = "MPa", method = "RE"),
    Property("power", "电源", "string", "[ON,OFF]", method = "RW"),
    Property("relay", "1 号回路接触器", "string", "[CLOSED,OPENED]", method = "RW"),
).associateBy { "valve.${it.propertyCode}" }

private val VALUES = mapOf("valve.flow" to "12.5", "valve.pressure" to "0.32", "valve.power" to "ON", "valve.relay" to "OPENED")

/** 面板的各种情况，只在预览里看。[reply] 为 null 时下发成功 */
@Composable
private fun PanelPreview(
    dark: Boolean = false,
    properties: Map<String, Property> = PROPERTIES,
    values: Map<String, String> = VALUES,
    controllable: Boolean = true,
    reply: (suspend () -> Unit)? = null,
) = TLTheme(dark) {
    var latest by remember { mutableStateOf(values) }
    val scope = rememberCoroutineScope()
    val commands = remember {
        PanelCommands(scope, timeout = 2.seconds) { command, params ->
            delay(1.seconds)
            reply?.invoke()
            latest = latest + (command to params.values.first())
        }
    }
    Box(Modifier.background(TLTheme.colors.surfacePage).verticalScroll(rememberScrollState()).padding(TLSize.space4)) {
        PanelView(Panels.parse(PANEL, "zh-CN").orEmpty(), properties, latest, controllable, commands)
    }
}

@Preview
@Composable
private fun PanelNormalPreview() = PanelPreview()

@Preview
@Composable
private fun PanelDarkPreview() = PanelPreview(dark = true)

@Preview(fontScale = 2f)
@Composable
private fun PanelLargeTextPreview() = PanelPreview()

/** 属性从物模型里删掉了、数字不对、开关上报的值不认识；最后一个认不出哪个是开，不能操作 */
@Preview
@Composable
private fun PanelMissingPreview() = PanelPreview(
    properties = PROPERTIES - "valve.flow" + ("valve.relay" to Property("relay", "1 号回路接触器", "string", "[AUTO,MANUAL]", method = "RW")),
    values = mapOf("valve.pressure" to "NaN", "valve.power" to "UNKNOWN", "valve.relay" to "AUTO"),
)

@Preview
@Composable
private fun PanelReadOnlyPreview() = PanelPreview(controllable = false)

@Preview
@Composable
private fun PanelFailedPreview() = PanelPreview(reply = { error("设备拒绝执行") })

@Preview
@Composable
private fun PanelTimeoutPreview() = PanelPreview(reply = { awaitCancellation() })
