package com.mqttsnet.thinglinks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/** 一级页面的统一骨架：标题、页面背景和页边距 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenScaffold(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(modifier, topBar = { TopAppBar(title = { Text(title) }) }) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(horizontal = TLSize.space4, vertical = TLSize.space3),
            verticalArrangement = Arrangement.spacedBy(TLSize.space3),
            content = content,
        )
    }
}

@Preview
@Composable
private fun ScreenScaffoldPreview() = TLTheme { ScreenScaffold("设备") { TLCard { TLListRow("客厅", detail = "3 台设备") } } }
