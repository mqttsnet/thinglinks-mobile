package com.mqttsnet.thinglinks.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 只有图标的按钮，点击区域不小于 48
 *
 * @param label 只给读屏用
 */
@Composable
fun TLIconButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    IconButton(onClick, modifier, enabled) { Icon(painterResource(icon), label) }

@Composable
private fun Samples() = Row {
    TLIconButton(TLIcons.Scan, "扫一扫", {})
    TLIconButton(TLIcons.Trash, "删除", {}, enabled = false)
}

@Preview
@Composable
private fun TLIconButtonPreview() = TLTheme { TLCard { Samples() } }

@Preview
@Composable
private fun TLIconButtonDarkPreview() = TLTheme(dark = true) { TLCard { Samples() } }

@Preview(fontScale = 2f)
@Composable
private fun TLIconButtonLargePreview() = TLTheme { TLCard { Samples() } }
