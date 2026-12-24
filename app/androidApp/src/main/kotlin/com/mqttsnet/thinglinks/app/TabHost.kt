package com.mqttsnet.thinglinks.app

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.alarm.AlarmListScreen
import com.mqttsnet.thinglinks.feature.device.DeviceListScreen

/** @property content 参数是标签的名称，用作页面标题 */
internal class TabItem(val code: String, val title: String, @DrawableRes val icon: Int, val content: @Composable (title: String) -> Unit)

/** 标签栏和正在看的标签。标签由平台配置，随时会增减，所以不用导航组件：它的图一变就会回到第一个标签 */
@Composable
internal fun TabHost(tabs: List<TabItem>) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    // 正在看的标签被收回时，回到第一个
    val current = tabs.find { it.code == selected } ?: tabs.first()
    // 记住现在看的，以后收回的又放开时不会突然跳回去
    LaunchedEffect(current.code) { selected = current.code }
    BackHandler(enabled = current != tabs.first()) { selected = tabs.first().code }
    val pages = rememberSaveableStateHolder()
    Scaffold(
        bottomBar = {
            if (tabs.size > 1) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == current,
                            onClick = { selected = tab.code },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        },
    ) { insets ->
        Box(Modifier.padding(insets).consumeWindowInsets(insets)) {
            pages.SaveableStateProvider(current.code) { current.content(current.title) }
        }
    }
}

@Composable
private fun Samples() = TabHost(listOf(TabItem("device", "设备", TLIcons.Devices) { DeviceListScreen(it) }, TabItem("alarm", "名称很长的告警中心", TLIcons.Bell) { AlarmListScreen(it) }))

@Preview
@Composable
private fun TabHostPreview() = TLTheme { Samples() }

@Preview
@Composable
private fun TabHostDarkPreview() = TLTheme(dark = true) { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun TabHostLargePreview() = TLTheme { Samples() }
