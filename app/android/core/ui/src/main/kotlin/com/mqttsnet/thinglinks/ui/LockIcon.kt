package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 不能操作时的小锁，和 [Guarded] 一起用
 *
 * @param reason 不能操作的原因，读给读屏的用户听。为 null 时不显示
 */
@Composable
fun LockIcon(reason: String?) {
    if (reason != null) Icon(painterResource(TLIcons.Lock), reason, Modifier.size(16.dp))
}

@Preview
@Composable
private fun LockIconPreview() = TLTheme { TLCard { TLListRow("管理房间", onClick = {}, trailing = { LockIcon("需要空间管理员") }) } }
