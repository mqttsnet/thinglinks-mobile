package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.R
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

enum class TLStateKind(internal val icon: Int, internal val title: Int) {
    Loading(TLIcons.Devices, R.string.state_loading),
    Empty(TLIcons.Devices, R.string.state_empty),
    Error(TLIcons.Alert, R.string.state_error),
    Offline(TLIcons.WifiOff, R.string.state_offline),
    Forbidden(TLIcons.Lock, R.string.state_forbidden),
    SignedOut(TLIcons.User, R.string.state_signed_out),
}

/** 加载、空、错误、离线、无权限、未登录的统一展示 */
@Composable
fun TLStateView(
    kind: TLStateKind,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    val colors = TLTheme.colors
    val heading = title ?: stringResource(kind.title)
    Column(
        modifier.fillMaxWidth().padding(TLSize.space8),
        verticalArrangement = Arrangement.spacedBy(TLSize.space2),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (kind == TLStateKind.Loading) {
            CircularProgressIndicator(Modifier.semantics { contentDescription = heading })
            return@Column
        }
        Icon(painterResource(kind.icon), contentDescription = null, Modifier.size(40.dp), tint = colors.textTertiary)
        Text(heading, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (message != null) Text(message, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(TLSize.space2))
            TLButton(action, onAction, variant = TLButtonVariant.Secondary)
        }
    }
}

@Preview
@Composable
private fun TLStateViewPreview() = TLTheme { TLStateView(TLStateKind.Offline, message = "请检查网络", action = "重试") }
