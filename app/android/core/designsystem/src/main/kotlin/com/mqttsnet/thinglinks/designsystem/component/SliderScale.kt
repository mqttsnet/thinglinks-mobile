package com.mqttsnet.thinglinks.designsystem.component

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** 滑块的刻度。物模型里的范围和步长可能写错，这时 [valid] 为 false，不能拖动 */
internal class SliderScale(private val min: Double, private val max: Double, private val step: Double) {
    val valid = max > min && step > 0
    val range = if (valid) min.toFloat()..max.toFloat() else 0f..1f

    /** 中间有几格，读屏按它一格一格调 */
    val stops: Int get() = if (valid) (kotlin.math.ceil((max - min) / step - ROUNDING).roundToInt() - 1).coerceAtLeast(0) else 0

    fun clamp(value: Double): Double = if (valid) value.coerceIn(min, max) else min

    /** 最近的一格。最后一格可以短一些，保证能到最大值 */
    fun snap(value: Double): Double {
        if (!valid) return min
        if (value >= max) return max
        val snapped = min + ((value - min) / step).roundToLong() * step
        // 小数相加有误差
        return BigDecimal(snapped.coerceIn(min, max)).setScale(DIGITS, RoundingMode.HALF_UP).toDouble()
    }

    /** 读屏要求调到 [target]，至少移动一格 */
    fun move(from: Double, target: Double): Double {
        val next = snap(target)
        return if (next != from) next else snap(if (target > from) from + step else from - step)
    }

    companion object {
        private const val DIGITS = 6
        private const val ROUNDING = 1e-9

        fun text(value: Double): String = BigDecimal(value).setScale(DIGITS, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    }
}
