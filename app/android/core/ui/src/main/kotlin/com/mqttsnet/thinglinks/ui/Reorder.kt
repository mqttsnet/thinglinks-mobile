package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 把第 [from] 个移到第 [to] 个，其余依次顺延。位置不对时不变 */
fun <T> List<T>.moved(from: Int, to: Int): List<T> =
    if (from == to || from !in indices || to !in indices) this else toMutableList().apply { add(to, removeAt(from)) }

/**
 * 上移和下移。已经在两头时对应的按钮不能点
 *
 * @param name 要移动的是什么，读屏时用
 * @param onMove 移到第几个
 */
@Composable
fun ReorderButtons(name: String, index: Int, count: Int, onMove: (to: Int) -> Unit, enabled: Boolean = true) = Row {
    IconButton({ onMove(index - 1) }, enabled = enabled && index > 0) {
        Icon(painterResource(TLIcons.ArrowUp), contentDescription = stringResource(R.string.common_move_up) + name)
    }
    IconButton({ onMove(index + 1) }, enabled = enabled && index < count - 1) {
        Icon(painterResource(TLIcons.ArrowDown), contentDescription = stringResource(R.string.common_move_down) + name)
    }
}

@Preview(showBackground = true)
@Composable
private fun ReorderButtonsPreview() = TLTheme { ReorderButtons("客厅", index = 0, count = 2, onMove = {}) }
