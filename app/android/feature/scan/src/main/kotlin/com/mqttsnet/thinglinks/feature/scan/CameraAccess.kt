package com.mqttsnet.thinglinks.feature.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

internal enum class CameraAccess { Asking, Granted, Denied, Unsupported }

/** 能不能用相机。没有权限时进入页面就申请一次 */
@Composable
internal fun rememberCameraAccess(): CameraAccess {
    val context = LocalContext.current
    val supported = remember(context) { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) }
    var granted by remember(context) { mutableStateOf(context.cameraGranted()) }
    // 旋转屏幕后不重复申请
    var asked by rememberSaveable { mutableStateOf(false) }
    var answered by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        answered = true
    }
    // 可能刚从系统设置里打开了权限
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = context.cameraGranted() }
    LaunchedEffect(launcher) {
        if (supported && !granted && !asked) {
            asked = true
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
    return when {
        !supported -> CameraAccess.Unsupported
        granted -> CameraAccess.Granted
        answered -> CameraAccess.Denied
        else -> CameraAccess.Asking
    }
}

private fun Context.cameraGranted() = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
