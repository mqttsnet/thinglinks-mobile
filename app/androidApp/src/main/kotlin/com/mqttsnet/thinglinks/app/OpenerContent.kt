package com.mqttsnet.thinglinks.app

import android.content.res.Resources
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.mqttsnet.thinglinks.designsystem.R as DesignR
import com.mqttsnet.thinglinks.designsystem.component.TLDialog
import com.mqttsnet.thinglinks.designsystem.component.TLDialogAction
import com.mqttsnet.thinglinks.designsystem.component.TLToastHost
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.feature.space.R as SpaceR
import com.mqttsnet.thinglinks.feature.space.TenantEntryScreen
import com.mqttsnet.thinglinks.ui.rememberToast

internal const val ENTER_TENANT = "enter-tenant"

/** 打开目标时的提示和询问。放在根页面最上层，换企业重建界面时不会消失 */
@Composable
internal fun BoxScope.OpenerOverlay(opener: TargetOpener, toast: TLToastState) {
    val prompt by opener.prompt.collectAsStateWithLifecycle()
    val resources = LocalResources.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(opener, toast, lifecycle, resources) {
        // 在后台得到的结果，回到前台再提示
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { opener.notices.collect { toast.show(resources.text(it)) } }
    }
    // 留出标签栏的高度，不挡住它
    TLToastHost(toast, Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(bottom = 80.dp))
    (prompt as? OpenPrompt.Discard)?.let {
        TLDialog(stringResource(DesignR.string.open_discard), listOf(TLDialogAction(stringResource(DesignR.string.common_leave), danger = true, it.leave)), opener::cancel)
    }
}

/** 需要用户确认企业时打开确认页，目标可以打开时打开对应的页面。每次重建界面都要重新接上 */
@Composable
internal fun OpenerNavigation(opener: TargetOpener, navigation: NavController) {
    val prompt by opener.prompt.collectAsStateWithLifecycle()
    val invitation by opener.invitation.collectAsStateWithLifecycle()
    val entering = prompt is OpenPrompt.Tenant
    LaunchedEffect(navigation, entering) {
        if (entering) navigation.open(ENTER_TENANT) else navigation.popBackStack(ENTER_TENANT, inclusive = true)
    }
    LaunchedEffect(navigation, invitation) {
        // 已经打开着的预览页是另一个邀请，换成新的
        if (invitation != null) navigation.navigate(SPACE_JOIN) { popUpTo(SPACE_JOIN) { inclusive = true } }
    }
}

@Composable
internal fun EnterTenantPage(opener: TargetOpener) {
    val prompt by opener.prompt.collectAsStateWithLifecycle()
    // 关闭动画期间已经没有内容了，继续显示原来的
    val last = remember { mutableStateOf<OpenPrompt.Tenant?>(null) }
    val shown = (prompt as? OpenPrompt.Tenant)?.also { last.value = it } ?: last.value ?: return
    val state by shown.entry.state.collectAsStateWithLifecycle()
    val pending by shown.submission.pending.collectAsStateWithLifecycle()
    TenantEntryScreen(state, busy = pending != null, rememberToast(shown.submission), shown.entry::load, shown::enter, onCancel = opener::cancel)
}

private fun Resources.text(notice: OpenNotice): String = when (notice) {
    OpenNotice.NotMine -> getString(R.string.open_notification_not_mine)
    OpenNotice.MessagesSoon -> getString(R.string.open_messages_soon)
    OpenNotice.DeviceClaimSoon -> getString(R.string.open_device_claim_soon)
    OpenNotice.TenantLeft -> getString(R.string.open_tenant_left)
    is OpenNotice.TenantDisabled -> getString(SpaceR.string.space_join_disabled, tenantName(notice.name))
    is OpenNotice.TenantSwitched -> getString(R.string.open_tenant_switched, tenantName(notice.name))
    is OpenNotice.Failed -> notice.message
}

private fun Resources.tenantName(name: String?) = name ?: getString(SpaceR.string.space_join_other_tenant)
