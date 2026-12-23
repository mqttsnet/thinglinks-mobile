package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.space.R

/** 说明每种角色能做什么 */
@Composable
internal fun RoleGuide() = TLCard {
    Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3)) {
        listOf(
            R.string.space_role_owner to R.string.space_member_roles_owner,
            R.string.space_role_admin to R.string.space_member_roles_admin,
            R.string.space_role_member to R.string.space_member_roles_member,
        ).forEach { (role, detail) ->
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                Text(stringResource(role), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(detail), color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview
@Composable
private fun RoleGuidePreview() = TLTheme { RoleGuide() }
