package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.component.TLTagTone
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R
import com.mqttsnet.thinglinks.feature.space.SpaceRole

/** 空间角色标签 */
@Composable
internal fun RoleTag(role: SpaceRole) = TLTag(
    stringResource(role.label),
    tone = when (role) {
        SpaceRole.OWNER -> TLTagTone.Brand
        SpaceRole.ADMIN -> TLTagTone.Ok
        SpaceRole.MEMBER, SpaceRole.UNKNOWN -> TLTagTone.Neutral
    },
)

internal val SpaceRole.label
    get() = when (this) {
        SpaceRole.UNKNOWN -> R.string.space_role_unknown
        SpaceRole.MEMBER -> R.string.space_role_member
        SpaceRole.ADMIN -> R.string.space_role_admin
        SpaceRole.OWNER -> R.string.space_role_owner
    }

@Preview
@Composable
private fun RoleTagPreview() = TLTheme { Column { SpaceRole.entries.forEach { RoleTag(it) } } }
