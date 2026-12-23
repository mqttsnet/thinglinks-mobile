package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 空间缩略图。下面垫一层卡片底色，放在重点卡里才看得清 */
@Composable
internal fun SpaceThumb() =
    Image(painterResource(TLIllustrations.SpaceThumb), contentDescription = null, Modifier.size(84.dp, 63.dp).background(TLTheme.colors.surfaceCard, RoundedCornerShape(TLSize.radiusM)))

@Preview
@Composable
private fun SpaceThumbPreview() = TLTheme { SpaceThumb() }
