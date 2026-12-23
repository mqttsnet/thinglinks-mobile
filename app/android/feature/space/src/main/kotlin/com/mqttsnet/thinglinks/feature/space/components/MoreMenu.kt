package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.access.Permission
import com.mqttsnet.thinglinks.feature.space.guarded
import com.mqttsnet.thinglinks.ui.Notice

internal class MenuAction(val label: String, val permission: Permission, val danger: Boolean = false, val onClick: () -> Unit)

/** 更多操作。没有资源权限的不列出，一项都没有时不显示按钮 */
@Composable
internal fun MoreMenu(description: String, notice: Notice, actions: List<MenuAction>) {
    val visible = actions.filter { it.permission != Permission.HIDDEN }
    if (visible.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton({ expanded = true }) { Icon(painterResource(TLIcons.More), contentDescription = description) }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            visible.forEach { action ->
                val run = guarded(action.permission, notice, action.onClick)
                DropdownMenuItem(
                    text = { Text(action.label) },
                    onClick = {
                        expanded = false
                        run()
                    },
                    colors = MenuDefaults.itemColors(textColor = TLTheme.colors.run { if (action.danger) dangerText else textPrimary }),
                )
            }
        }
    }
}
