package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.designsystem.R as DesignR

/** 项目标志。颜色固定用 `logo`，不跟随主题色 */
@Composable
fun TLLogo(modifier: Modifier = Modifier) {
    val painter = painterResource(DesignR.drawable.tl_logo)
    Icon(
        painter,
        contentDescription = stringResource(R.string.logo_name),
        modifier.width(78.dp).aspectRatio(painter.intrinsicSize.run { width / height }),
        tint = TLTheme.colors.logo,
    )
}

@Preview(showBackground = true)
@Composable
private fun TLLogoPreview() = TLTheme { TLLogo() }
