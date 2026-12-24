package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 标题右侧的文字按钮
 *
 * @param reason 不能操作的原因，由 [Guarded] 提供，显示小锁
 */
@Composable
fun TextAction(text: String, onClick: () -> Unit, reason: String? = null) =
    TextButton(onClick, colors = ButtonDefaults.textButtonColors(contentColor = TLTheme.colors.brand)) {
        Row(horizontalArrangement = Arrangement.spacedBy(TLSize.space1), verticalAlignment = Alignment.CenterVertically) {
            LockIcon(reason)
            Text(text)
        }
    }

@Preview(showBackground = true)
@Composable
private fun TextActionPreview() = TLTheme {
    Column {
        TextAction("编辑", {})
        TextAction("管理", {}, reason = "需要空间管理员")
    }
}
