package com.mqttsnet.thinglinks.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** 滑块按步长取整，最后一格可以短一些 */
class SliderScaleTest {
    /** 滑块按步长取整，最后一格可以短一些；读屏一格一格调 */
    @Test
    fun sliderScale() {
        val scale = SliderScale(16.0, 30.0, 0.5)
        assertEquals(listOf(16.0, 21.5, 21.5, 30.0, 30.0, 16.0), listOf(16.2, 21.3, 21.7, 29.9, 99.0, -5.0).map(scale::snap))
        assertEquals(27, scale.stops)
        assertEquals(22.0, scale.move(21.5, 22.0))
        assertEquals(21.0, scale.move(21.5, 21.0))
        assertEquals(22.0, scale.move(21.5, 21.6), "不到一格也要动")
        assertEquals(30.0, scale.move(30.0, 30.4))
        val uneven = SliderScale(0.0, 10.0, 3.0)
        assertEquals(3, uneven.stops)
        assertEquals(listOf(9.0, 10.0), listOf(uneven.snap(9.4), uneven.snap(10.0)))
        // 按读屏的调法从头走到尾，每一格都走到
        var at = 0.0
        val seen = mutableListOf(at)
        while (at < 10.0 && seen.size < 9) {
            at = uneven.move(at, at + 10.0 / (uneven.stops + 1))
            seen += at
        }
        assertEquals(listOf(0.0, 3.0, 6.0, 9.0, 10.0), seen)
        assertEquals("0.3", SliderScale.text(SliderScale(0.0, 1.0, 0.1).snap(0.31)), "没有小数误差")
        assertEquals("100", SliderScale.text(100.0))
        listOf(SliderScale(5.0, 5.0, 1.0), SliderScale(9.0, 1.0, 1.0), SliderScale(0.0, 10.0, 0.0), SliderScale(0.0, Double.NaN, 1.0)).forEach {
            assertFalse(it.valid)
            it.snap(3.0)
            it.clamp(3.0)
            it.stops
        }
    }
}
