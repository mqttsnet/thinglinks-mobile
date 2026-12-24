package com.mqttsnet.thinglinks.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLIconButton
import com.mqttsnet.thinglinks.designsystem.component.TLLogo
import com.mqttsnet.thinglinks.designsystem.component.TLToastHost
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.cardShadow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R

/**
 * 登录类页面的版式：上面是标志和插图，下面一张表单卡片
 *
 * @param onBack 传入后显示返回按钮
 * @param footer 表单卡片下面的内容
 */
@Composable
fun AccountScaffold(
    @DrawableRes illustration: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    toast: TLToastState? = null,
    footer: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = TLTheme.colors
    val fade = with(LocalDensity.current) { 330.dp.toPx() }
    Scaffold(modifier.imePadding(), snackbarHost = { if (toast != null) TLToastHost(toast) }) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(colors.brandSoft, colors.surfacePage), endY = fade))
                .verticalScroll(rememberScrollState())
                .padding(insets)
                .padding(start = TLSize.space4, end = TLSize.space4, bottom = TLSize.space6),
        ) {
            Box(Modifier.fillMaxWidth().height(184.dp)) {
                Image(painterResource(illustration), contentDescription = null, Modifier.align(Alignment.BottomEnd).height(173.dp), alignment = Alignment.BottomEnd)
                // 有返回按钮的是后续步骤，标志在上一步已经看到过，再放会压住插图
                if (onBack == null) {
                    TLLogo(Modifier.padding(start = TLSize.space1, top = TLSize.space3))
                } else {
                    TLIconButton(TLIcons.ChevronLeft, stringResource(R.string.common_back), onBack, Modifier.padding(top = TLSize.space3))
                }
            }
            val shape = RoundedCornerShape(24.dp)
            Column(
                Modifier.fillMaxWidth().then(cardShadow(shape)).background(colors.surfaceCard, shape).padding(TLSize.space5),
                Arrangement.spacedBy(TLSize.space4),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(TLSize.space1)) {
                    Text(title, Modifier.semantics { heading() }, color = colors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    Text(message, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                content()
            }
            footer()
        }
    }
}

@Preview
@Composable
private fun AccountScaffoldPreview() = TLTheme {
    AccountScaffold(TLIllustrations.SignIn, "登录", "没有注册过的手机号，验证后会自动创建账号") { TLButton("获取验证码", {}, Modifier.fillMaxWidth()) }
}

@Preview
@Composable
private fun AccountScaffoldDarkPreview() = TLTheme(dark = true) {
    AccountScaffold(TLIllustrations.Code, "登录", "验证码已发送到 138****0000", onBack = {}) { TLButton("登录", {}, Modifier.fillMaxWidth()) }
}
