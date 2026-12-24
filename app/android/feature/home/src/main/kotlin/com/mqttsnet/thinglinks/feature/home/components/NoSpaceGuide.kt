package com.mqttsnet.thinglinks.feature.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLIllustrations
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.home.HomeRoutes
import com.mqttsnet.thinglinks.generated.AppResource
import com.mqttsnet.thinglinks.strings.R
import com.mqttsnet.thinglinks.ui.Guarded
import com.mqttsnet.thinglinks.ui.GuideOption
import com.mqttsnet.thinglinks.ui.GuideScaffold

/** 还没有空间：创建一个，或者加入别人的 */
@Composable
internal fun NoSpaceGuide(routes: HomeRoutes) =
    GuideScaffold(TLIllustrations.SpaceEmpty, stringResource(R.string.home_empty_title), stringResource(R.string.home_empty_message)) {
        Guarded(AppResource.SPACE_ADD) {
            GuideOption(TLIcons.Plus, stringResource(R.string.space_create_title), routes.createSpace, detail = stringResource(R.string.home_empty_create_detail))
        }
        GuideOption(TLIcons.Scan, stringResource(R.string.tenant_none_scan), routes.scan, detail = stringResource(R.string.home_empty_scan_detail))
        GuideOption(TLIcons.UserPlus, stringResource(R.string.space_join_title), routes.joinSpace, detail = stringResource(R.string.home_empty_join_detail))
    }

@Preview
@Composable
private fun NoSpaceGuidePreview() = TLTheme { NoSpaceGuide(HomeRoutes({ _, _ -> }, {}, {}, {}, {}, {}, {}, {})) }
