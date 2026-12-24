package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLButton
import com.mqttsnet.thinglinks.designsystem.component.TLButtonVariant
import com.mqttsnet.thinglinks.designsystem.component.TLDialog
import com.mqttsnet.thinglinks.designsystem.component.TLDialogAction
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.strings.R

/** 退出登录，点击后先确认 */
@Composable
fun SignOutButton(onSignOut: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(R.string.auth_sign_out)
    TLButton(label, { confirming = true }, modifier.fillMaxWidth(), TLButtonVariant.Danger, enabled, loading)
    if (confirming) {
        val signOut = TLDialogAction(label, danger = true) {
            confirming = false
            onSignOut()
        }
        TLDialog(stringResource(R.string.auth_sign_out_confirm), listOf(signOut), onCancel = { confirming = false })
    }
}

@Preview
@Composable
private fun SignOutButtonPreview() = TLTheme { SignOutButton({}) }
