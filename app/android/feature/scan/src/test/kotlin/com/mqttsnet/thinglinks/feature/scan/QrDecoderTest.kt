package com.mqttsnet.thinglinks.feature.scan

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class QrDecoderTest {
    private fun code(content: String) = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4))

    /** 画成相机的亮度画面：放大、加背景，每行末尾有多余的字节 */
    private fun BitMatrix.photo(cell: Int, width: Int, height: Int, stride: Int, turned: Boolean = false): ByteArray {
        val data = ByteArray(stride * height) { 90 }
        val left = (width - this.width * cell) / 2
        val top = (height - this.height * cell) / 2
        for (y in 0 until this.height * cell) {
            for (x in 0 until this.width * cell) {
                val dark = if (turned) this[y / cell, this.height - 1 - x / cell] else this[x / cell, y / cell]
                data[(top + y) * stride + left + x] = if (dark) 40 else 200.toByte()
            }
        }
        return data
    }

    @Test
    fun decodesCameraFrames() {
        val decoder = QrDecoder()
        assertNull(decoder.decode(ByteArray(1280 * 720), 1280, 1280, 720), "没有二维码")
        val content = """{"scene":"spaceInvitation","tenantId":"1234567890123456789","token":"${"a1B2-".repeat(12)}"}"""
        for (turned in listOf(false, true)) {
            assertEquals(content, decoder.decode(code(content).photo(cell = 6, 1280, 720, stride = 1344, turned), 1344, 1280, 720))
        }
        assertEquals("空间邀请😀", decoder.decode(code("空间邀请😀").photo(8, 640, 480, 640), 640, 640, 480))
    }
}
