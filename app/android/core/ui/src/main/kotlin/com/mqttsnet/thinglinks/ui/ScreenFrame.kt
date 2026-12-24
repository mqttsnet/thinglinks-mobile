package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.component.TLIconButton
import com.mqttsnet.thinglinks.designsystem.component.TLToastHost
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.strings.R

/** [ScreenScaffold] 和 [ListScaffold] 共用的部分：标题栏、短提示、进度条，并避开键盘 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenFrame(
    title: (@Composable () -> Unit)?,
    modifier: Modifier,
    onBack: (() -> Unit)?,
    toast: TLToastState?,
    busy: Boolean,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    val shown = toast ?: rememberToastState()
    CompositionLocalProvider(LocalToast provides shown) {
        Scaffold(
            modifier.imePadding(),
            topBar = {
                if (title != null) {
                    TopAppBar(
                        title = title,
                        navigationIcon = { if (onBack != null) TLIconButton(TLIcons.ChevronLeft, stringResource(R.string.common_back), onBack) },
                        actions = actions,
                    )
                }
            },
            snackbarHost = { TLToastHost(shown) },
        ) { insets ->
            Box(Modifier.fillMaxSize().padding(insets)) {
                content()
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}
