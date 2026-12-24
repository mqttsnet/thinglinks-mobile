package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLSkeleton
import com.mqttsnet.thinglinks.designsystem.component.TLSkeletonShape
import com.mqttsnet.thinglinks.designsystem.component.TLToastState
import com.mqttsnet.thinglinks.designsystem.component.rememberToastState
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceRepository
import com.mqttsnet.thinglinks.ui.IconBadge
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.LoadStateContent
import com.mqttsnet.thinglinks.ui.R as UiR

/** 放到首页常用，或者移出。已经满了时只提示 */
@Composable
internal fun FavoriteRow(state: LoadState<List<String>>, device: String, toast: TLToastState, onRetry: () -> Unit, onChange: (favorite: Boolean) -> Unit) {
    val limit = stringResource(UiR.string.favorite_edit_limit, SpaceRepository.MAX_FAVORITES)
    LoadStateContent(state, onRetry, loading = { TLSkeleton(TLSkeletonShape.Text, Modifier.padding(TLSize.space4), rows = 1) }) { devices ->
        val favorite = device in devices
        TLListRow(
            stringResource(if (favorite) R.string.favorite_remove else R.string.favorite_add),
            Modifier.clickable(role = Role.Button) {
                if (!favorite && devices.size >= SpaceRepository.MAX_FAVORITES) toast.show(limit) else onChange(!favorite)
            },
            leading = { IconBadge(if (favorite) TLIcons.StarFill else TLIcons.Star) },
        )
    }
}

@Preview
@Composable
private fun FavoriteRowPreview() = TLTheme {
    TLCard {
        Column {
            FavoriteRow(LoadState.Loaded(emptyList()), "d1", rememberToastState(), {}, {})
            FavoriteRow(LoadState.Loaded(listOf("d1")), "d1", rememberToastState(), {}, {})
        }
    }
}
