package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mqttsnet.thinglinks.designsystem.component.TLIconButton
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.ui.Guarded
import com.mqttsnet.thinglinks.ui.LockIcon

internal class MenuAction(val label: String, val permission: Permission, val danger: Boolean = false, val onClick: () -> Unit)

/** 更多操作。没有资源权限的不列出，一项都没有时不显示按钮 */
@Composable
internal fun MoreMenu(description: String, actions: List<MenuAction>) {
    val visible = actions.filter { it.permission != Permission.HIDDEN }
    if (visible.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    Box {
        TLIconButton(TLIcons.More, description, { expanded = true })
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            visible.forEach { action ->
                Guarded(action.permission, action.onClick) { reason, onClick ->
                    DropdownMenuItem(
                        text = { Text(action.label) },
                        onClick = {
                            expanded = false
                            onClick()
                        },
                        trailingIcon = reason?.let { { LockIcon(it) } },
                        colors = MenuDefaults.itemColors(textColor = TLTheme.colors.run { if (action.danger && reason == null) dangerText else textPrimary }),
                    )
                }
            }
        }
    }
}
