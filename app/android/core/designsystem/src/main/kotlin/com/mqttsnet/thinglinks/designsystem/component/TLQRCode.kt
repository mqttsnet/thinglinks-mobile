package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import kotlin.math.floor

/**
 * 二维码。固定白底黑码，深色模式也一样，反过来很多扫码程序认不出。
 *
 * @param content 不能为空
 * @param description 读屏说明，写清楚是做什么用的
 */
@Composable
fun TLQRCode(content: String, description: String, modifier: Modifier = Modifier) {
    val matrix = remember(content) { qrMatrix(content) }
    Canvas(
        modifier.aspectRatio(1f).semantics {
            contentDescription = description
            role = Role.Image
        },
    ) {
        drawRect(Color.White)
        // 每一格都取整数像素，格子之间才没有缝
        val cell = floor(size.minDimension / matrix.width)
        val margin = floor((size.minDimension - cell * matrix.width) / 2)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix[x, y]) drawRect(Color.Black, Offset(margin + x * cell, margin + y * cell), Size(cell, cell))
            }
        }
    }
}

/** 每个点对应一格，四周已经留了 4 格空白 */
internal fun qrMatrix(content: String): BitMatrix {
    val hints = mutableMapOf<EncodeHintType, Any>(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 4)
    // 指定编码会在二维码里多写一段标记，有的扫码程序不认识，所以只在有中文时才写
    if (content.any { it.code > 127 }) hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
    return QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
}

@Preview
@Composable
private fun TLQRCodePreview() = TLTheme(dark = true) { TLQRCode("https://example.com", "示例二维码", Modifier.size(220.dp)) }
