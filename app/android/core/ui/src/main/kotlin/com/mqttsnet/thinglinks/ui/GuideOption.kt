package com.mqttsnet.thinglinks.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 引导页里的一个选项 */
@Composable
fun GuideOption(@DrawableRes icon: Int, title: String, onClick: () -> Unit, modifier: Modifier = Modifier, detail: String? = null) =
    TLCard(modifier) { TLListRow(title, detail = detail, onClick = onClick, leading = { IconBadge(icon) }) }

@Preview
@Composable
private fun GuideOptionPreview() = TLTheme { GuideOption(TLIcons.Scan, "扫描空间邀请", {}, detail = "会同时加入空间和它所属的企业") }
