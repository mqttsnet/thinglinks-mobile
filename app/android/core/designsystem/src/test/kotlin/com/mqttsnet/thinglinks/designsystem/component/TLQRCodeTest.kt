package com.mqttsnet.thinglinks.designsystem.component

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TLQRCodeTest {
    @Test
    fun leavesAQuietZone() {
        val matrix = qrMatrix("空间邀请")
        val last = matrix.width - 1
        for (i in 0..last) {
            for (margin in 0 until 4) {
                assertFalse(matrix[i, margin] || matrix[margin, i] || matrix[i, last - margin] || matrix[last - margin, i], "四周留 4 格空白")
            }
        }
        assertTrue(matrix[4, 4], "空白之内就是定位图案")
    }
}
