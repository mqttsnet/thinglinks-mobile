package com.mqttsnet.thinglinks.feature.scan

import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

/** 从一帧画面里识别二维码。不能同时在多个线程里使用 */
class QrDecoder {
    private val reader = QRCodeReader()

    /**
     * 画面方向不影响识别，不用先旋转。
     *
     * @param luminance 亮度数据，就是 YUV 画面的 Y 平面
     * @param rowStride 每一行占多少字节，可能比宽度多
     */
    fun decode(luminance: ByteArray, rowStride: Int, width: Int, height: Int): String? = try {
        val source = PlanarYUVLuminanceSource(luminance, rowStride, height, 0, 0, width, height, false)
        reader.decode(BinaryBitmap(HybridBinarizer(source)), HINTS).text
    } catch (_: Exception) {
        // 没有二维码、二维码残缺都会抛异常，等下一帧就行，不能让相机停下来
        null
    } finally {
        reader.reset()
    }

    private companion object {
        val HINTS = mapOf(DecodeHintType.TRY_HARDER to true)
    }
}
