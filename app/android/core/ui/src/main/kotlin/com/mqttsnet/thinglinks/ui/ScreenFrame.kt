package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons

/** [ScreenScaffold] 和 [ListScaffold] 共用的部分：标题栏、短提示、进度条，并避开键盘 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenFrame(
    title: (@Composable () -> Unit)?,
    modifier: Modifier,
    onBack: (() -> Unit)?,
    notice: Notice?,
    busy: Boolean,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable () -> Unit,
) = Scaffold(
    modifier.imePadding(),
    topBar = {
        if (title != null) {
            TopAppBar(
                title = title,
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onBack) { Icon(painterResource(TLIcons.ChevronLeft), contentDescription = stringResource(R.string.common_back)) }
                    }
                },
                actions = actions,
            )
        }
    },
    snackbarHost = { if (notice != null) SnackbarHost(notice.host) },
) { insets ->
    Box(Modifier.fillMaxSize().padding(insets)) {
        content()
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}
