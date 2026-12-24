package com.mqttsnet.thinglinks.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Access
import com.mqttsnet.thinglinks.feature.access.SpaceAction
import com.mqttsnet.thinglinks.feature.space.SpaceRole
import com.mqttsnet.thinglinks.generated.AppResource

/** [Guarded] 里只有一个按钮时用它 */
@Composable
fun GuardedButton(
    text: String,
    action: SpaceAction,
    role: SpaceRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: TLButtonVariant = TLButtonVariant.Primary,
) = Guarded(action, role, onClick) { reason, press ->
    // 图标没有读屏的名称，原因放在按钮的状态里
    val described = if (reason == null) modifier else modifier.semantics { stateDescription = reason }
    TLButton(text, press, described, variant, icon = TLIcons.Lock.takeIf { reason != null })
}

@Preview
@Composable
private fun GuardedButtonPreview() = TLTheme {
    CompositionLocalProvider(LocalAccess provides Access(setOf(AppResource.SPACE_EDIT.code))) { GuardedButton("新建房间", SpaceAction.EDIT, SpaceRole.MEMBER, {}) }
}
