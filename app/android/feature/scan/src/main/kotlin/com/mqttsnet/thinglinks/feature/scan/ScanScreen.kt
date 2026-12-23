package com.mqttsnet.thinglinks.feature.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.SpaceInvitationCode
import com.mqttsnet.thinglinks.platform.permission.SystemPermission
import com.mqttsnet.thinglinks.ui.PermissionGate
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.TipCard
import com.mqttsnet.thinglinks.ui.rememberNotice

/**
 * 扫描空间邀请二维码
 *
 * @param onInvitation 扫到空间邀请，只会调用一次
 * @param onType 改为手动输入邀请码。没有企业时传 null，因为只有邀请码时不知道是哪家企业的
 */
@Composable
fun ScanScreen(onInvitation: (SpaceInvitationCode) -> Unit, onType: (() -> Unit)?, onBack: () -> Unit) {
    val notice = rememberNotice()
    val invalid = stringResource(R.string.scan_invalid)
    var broken by remember { mutableStateOf(false) }
    val session = remember(notice) { ScanSession(onInvitation, onInvalid = { notice.show(invalid) }) }
    ScreenScaffold(stringResource(UiR.string.scan_title), onBack = onBack, notice = notice) {
        PermissionGate(
            SystemPermission.Camera,
            title = stringResource(R.string.scan_denied_title),
            message = stringResource(if (onType == null) R.string.scan_denied_message_no_tenant else R.string.scan_denied_message),
            icon = TLIcons.Camera,
            unsupported = { Unavailable(onType) },
            alternative = { if (onType != null) TLButton(stringResource(R.string.scan_manual), onType, Modifier.fillMaxWidth(), TLButtonVariant.Secondary) },
        ) {
            if (broken) return@PermissionGate Unavailable(onType)
            Finder { CameraView(session::found, onUnavailable = { broken = true }, Modifier.fillMaxSize()) }
            Text(stringResource(R.string.scan_hint), Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            if (onType != null) TLButton(stringResource(R.string.scan_manual), onType, Modifier.fillMaxWidth(), TLButtonVariant.Secondary)
        }
    }
}

/** 取景框。相机打开前显示底色 */
@Composable
private fun Finder(camera: @Composable () -> Unit) {
    val colors = TLTheme.colors
    Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(TLSize.radiusL)).background(colors.surfaceTrack), Alignment.Center) {
        camera()
        Box(Modifier.fillMaxWidth(0.68f).aspectRatio(1f).border(2.dp, colors.brandOn, RoundedCornerShape(TLSize.radiusL)))
    }
}

/** 没有相机，或者相机打不开 */
@Composable
private fun Unavailable(onType: (() -> Unit)?) =
    TipCard(stringResource(if (onType == null) R.string.scan_unsupported_no_tenant else R.string.scan_unsupported), icon = TLIcons.Camera, warn = true) {
        if (onType != null) TLButton(stringResource(R.string.scan_manual), onType, Modifier.fillMaxWidth())
    }

@Preview
@Composable
private fun FinderPreview() = TLTheme { Finder {} }

@Preview
@Composable
private fun UnavailablePreview() = TLTheme { Unavailable(onType = {}) }

@Preview
@Composable
private fun UnavailableNoTenantPreview() = TLTheme(dark = true) { Unavailable(onType = null) }
