package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLTextField
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 放输入框的卡片，带内边距和间距 */
@Composable
fun FormCard(content: @Composable ColumnScope.() -> Unit) = TLCard { Column(Modifier.padding(TLSize.space4), Arrangement.spacedBy(TLSize.space3), content = content) }

@Preview
@Composable
private fun FormCardPreview() = TLTheme {
    FormCard {
        TLTextField("空间名称", "示范园", {})
        TLTextField("地址（选填）", "", {})
    }
}
