package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.feature.home.R
import com.mqttsnet.thinglinks.ui.GuideOption
import com.mqttsnet.thinglinks.ui.GuideScaffold
import com.mqttsnet.thinglinks.ui.R as UiR

/** 还没有空间：创建一个，或者加入别人的 */
@Composable
internal fun NoSpaceGuide(canCreate: Boolean, routes: HomeRoutes) =
    GuideScaffold(TLIllustrations.SpaceEmpty, stringResource(R.string.home_empty_title), stringResource(R.string.home_empty_message)) {
        if (canCreate) {
            GuideOption(TLIcons.Plus, stringResource(UiR.string.space_create_title), routes.createSpace, detail = stringResource(R.string.home_empty_create_detail))
        }
        GuideOption(TLIcons.Scan, stringResource(UiR.string.tenant_none_scan), routes.scan, detail = stringResource(R.string.home_empty_scan_detail))
        GuideOption(TLIcons.UserPlus, stringResource(UiR.string.space_join_title), routes.joinSpace, detail = stringResource(R.string.home_empty_join_detail))
    }

@Preview
@Composable
private fun NoSpaceGuidePreview() = TLTheme { NoSpaceGuide(canCreate = true, HomeRoutes({ _, _ -> }, {}, {}, {}, {}, {}, {}, {})) }
