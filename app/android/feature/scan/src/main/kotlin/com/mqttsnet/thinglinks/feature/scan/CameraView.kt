package com.mqttsnet.thinglinks.feature.scan

import android.util.Size
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.viewfinder.core.ImplementationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import java.util.concurrent.Executors

/**
 * 相机画面。离开页面或退到后台时自动停止。
 *
 * @param onText 识别到的内容，同一张码会反复收到
 * @param onUnavailable 相机打不开，例如没有摄像头
 */
@Composable
internal fun CameraView(onText: (String) -> Unit, onUnavailable: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val found by rememberUpdatedState(onText)
    val unavailable by rememberUpdatedState(onUnavailable)
    var request by remember { mutableStateOf<SurfaceRequest?>(null) }
    LaunchedEffect(context, owner) {
        val executor = Executors.newSingleThreadExecutor()
        val texts = Channel<String>(Channel.CONFLATED)
        val preview = Preview.Builder().build().apply { setSurfaceProvider { request = it } }
        val analysis = ImageAnalysis.Builder().setResolutionSelector(RESOLUTION).build().apply { setAnalyzer(executor, QrAnalyzer { texts.trySend(it) }) }
        var provider: ProcessCameraProvider? = null
        try {
            provider = ProcessCameraProvider.awaitInstance(context)
            val back = CameraSelector.DEFAULT_BACK_CAMERA
            provider.bindToLifecycle(owner, if (provider.hasCamera(back)) back else CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
            for (text in texts) found(text)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            // 没有摄像头、被其他应用占用、系统禁用相机，都改用手动输入
            unavailable()
        } finally {
            provider?.unbind(preview, analysis)
            executor.shutdown()
        }
    }
    // 画面放在圆角卡片里，要用可以裁剪的方式显示
    request?.let { CameraXViewfinder(it, modifier, ImplementationMode.EMBEDDED) }
}

/** 邀请二维码的内容较长，默认的 640×480 不够清楚 */
private val RESOLUTION = ResolutionSelector.Builder()
    .setResolutionStrategy(ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
    .build()

private class QrAnalyzer(private val onText: (String) -> Unit) : ImageAnalysis.Analyzer {
    private val decoder = QrDecoder()
    private var luminance = ByteArray(0)

    override fun analyze(image: ImageProxy) = image.use {
        val plane = image.planes[0]
        val buffer = plane.buffer
        // 每一帧大小相同，重复使用同一块内存
        if (luminance.size != buffer.remaining()) luminance = ByteArray(buffer.remaining())
        buffer.get(luminance)
        decoder.decode(luminance, plane.rowStride, image.width, image.height)?.let(onText) ?: Unit
    }
}
