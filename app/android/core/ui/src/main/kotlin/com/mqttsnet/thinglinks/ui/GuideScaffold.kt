package com.mqttsnet.thinglinks.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLCardTone
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 引导类页面的版式：插图和说明在上面，下面是可以做的几件事，用 [GuideOption] */
@Composable
fun GuideScaffold(@DrawableRes illustration: Int, title: String, message: String, modifier: Modifier = Modifier, options: @Composable ColumnScope.() -> Unit) =
    Column(modifier, Arrangement.spacedBy(TLSize.space3)) {
        TLCard(tone = TLCardTone.Tint) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = TLSize.space5, vertical = TLSize.space4),
                Arrangement.spacedBy(TLSize.space2),
                Alignment.CenterHorizontally,
            ) {
                Image(painterResource(illustration), contentDescription = null, Modifier.widthIn(max = 288.dp).fillMaxWidth().aspectRatio(320f / 168f))
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(
                    message,
                    // 刷新后说明变了要读出来
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = TLTheme.colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
        options()
    }

@Preview
@Composable
private fun GuideScaffoldPreview() = TLTheme {
    GuideScaffold(TLIllustrations.Tenant, "还没有加入企业", "设备和数据都归企业所有，加入企业后才能使用") {
        GuideOption(TLIcons.Building, "选择企业", {}, detail = "从允许自助加入的企业里选")
        GuideOption(TLIcons.Scan, "扫描空间邀请", {}, detail = "会同时加入空间和它所属的企业")
    }
}
