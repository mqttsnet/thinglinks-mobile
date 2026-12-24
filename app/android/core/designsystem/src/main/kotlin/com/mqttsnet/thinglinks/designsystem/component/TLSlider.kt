package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 滑块。拖动时只告诉外面用来显示，松手才算确定。旁边要另外写名称和数值
 *
 * @param label 只给读屏用，和 [unit] 一起读出来
 * @param onCommit 松手，或者用读屏调了一格
 * @param onChanging 拖动中，还没有确定
 */
@Composable
fun TLSlider(
    value: Double,
    label: String,
    min: Double,
    max: Double,
    onCommit: (Double) -> Unit,
    modifier: Modifier = Modifier,
    step: Double = 1.0,
    unit: String = "",
    enabled: Boolean = true,
    onChanging: (Double) -> Unit = {},
) {
    val scale = remember(min, max, step) { SliderScale(min, max, step) }
    var dragged by remember { mutableStateOf<Double?>(null) }
    val position = scale.clamp(dragged ?: value)
    val usable = enabled && scale.valid
    val colors = TLTheme.colors
    // 不把步长交给系统，否则会画出每一格的刻度
    val state = remember(scale) { SliderState(position.toFloat(), trackRange = scale.range) }
    SideEffect { state.value = position.toFloat() }
    Slider(
        state = state,
        onValueChange = {
            val next = scale.snap(it.toDouble())
            if (next != dragged) {
                dragged = next
                onChanging(next)
            }
        },
        modifier = modifier.clearAndSetSemantics {
            contentDescription = label
            stateDescription = SliderScale.text(position) + unit
            progressBarRangeInfo = ProgressBarRangeInfo(position.toFloat(), scale.range, scale.stops)
            if (usable) {
                setProgress { target ->
                    val next = scale.move(position, target.toDouble())
                    (next != position).also { if (it) onCommit(next) }
                }
            } else {
                disabled()
            }
        },
        enabled = usable,
        onValueChangeFinished = {
            val last = dragged
            dragged = null
            if (last != null && last != value) onCommit(last)
        },
        colors = SliderDefaults.colors(thumbColor = colors.brandFill, activeTrackColor = colors.brandFill, inactiveTrackColor = colors.surfaceTrack),
    )
}

@Composable
private fun Samples() = TLCard {
    var brightness by remember { mutableStateOf(40.0) }
    var shown by remember { mutableStateOf(40.0) }
    Column(Modifier.padding(TLSize.space4)) {
        Text("亮度 ${SliderScale.text(shown)}%")
        TLSlider(brightness, "亮度", 0.0, 100.0, { brightness = it }, unit = "%", onChanging = { shown = it })
        Text("温度 21.5℃")
        TLSlider(21.5, "温度", 16.0, 30.0, {}, step = 0.5, unit = "℃")
        Text("不可用")
        TLSlider(3.0, "不可用", 0.0, 10.0, {}, enabled = false)
    }
}

@Preview
@Composable
private fun TLSliderPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TLSliderDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TLSliderLargePreview() = TLTheme { Samples() }
