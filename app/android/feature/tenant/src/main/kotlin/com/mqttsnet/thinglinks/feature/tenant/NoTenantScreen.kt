package com.mqttsnet.thinglinks.feature.tenant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.GuideOption
import com.mqttsnet.thinglinks.ui.GuideScaffold
import com.mqttsnet.thinglinks.ui.R as UiR
import com.mqttsnet.thinglinks.ui.ScreenScaffold
import com.mqttsnet.thinglinks.ui.SignOutButton
import com.mqttsnet.thinglinks.ui.rememberNotice

@Composable
fun NoTenantScreen(model: NoTenantViewModel, onJoin: () -> Unit, onScan: () -> Unit) {
    val waiting by model.waiting.collectAsStateWithLifecycle()
    val pending by model.submission.pending.collectAsStateWithLifecycle()
    ScreenScaffold(title = null, notice = rememberNotice(model.submission), busy = pending == NoTenantViewModel.REFRESH) {
        NoTenantGuide(waiting, onJoin, onScan, model::refresh)
        SignOutButton(model::signOut, enabled = pending == null, loading = pending == NoTenantViewModel.SIGN_OUT)
    }
}

/** @param waiting 刷新过，但还没有企业添加我 */
@Composable
private fun NoTenantGuide(waiting: Boolean, onJoin: () -> Unit, onScan: () -> Unit, onRefresh: () -> Unit) = GuideScaffold(
    TLIllustrations.Tenant,
    stringResource(R.string.tenant_none_title),
    stringResource(if (waiting) R.string.tenant_none_pending else R.string.tenant_none_message),
) {
    GuideOption(TLIcons.Building, stringResource(R.string.tenant_join_title), onJoin, detail = stringResource(R.string.tenant_none_join_detail))
    GuideOption(TLIcons.Scan, stringResource(UiR.string.tenant_none_scan), onScan, detail = stringResource(R.string.tenant_none_scan_detail))
    GuideOption(TLIcons.Refresh, stringResource(UiR.string.common_refresh), onRefresh, detail = stringResource(R.string.tenant_none_refresh_detail))
}

@Preview
@Composable
private fun NoTenantPreview() = TLTheme { NoTenantGuide(waiting = false, {}, {}, {}) }

@Preview(fontScale = 1.8f)
@Composable
private fun NoTenantDarkPreview() = TLTheme(dark = true) { NoTenantGuide(waiting = true, {}, {}, {}) }
