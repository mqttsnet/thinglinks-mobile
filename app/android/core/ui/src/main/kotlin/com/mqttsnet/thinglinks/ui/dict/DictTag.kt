package com.mqttsnet.thinglinks.ui.dict

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.component.TLListRow
import com.mqttsnet.thinglinks.designsystem.component.TLTag
import com.mqttsnet.thinglinks.designsystem.component.TLTagTone
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.ui.LoadState
import com.mqttsnet.thinglinks.ui.currentLanguage

/** 用字典里的名称和颜色显示一个值。还没有取到、取不到或者字典里没有时显示原值 */
@Composable
fun DictTag(type: String, value: String, modifier: Modifier = Modifier) {
    val item = (dictState(type) as? LoadState.Loaded)?.value?.find { it.key == value }
    TLTag(item?.text(currentLanguage.code) ?: value, modifier, item?.tone?.tag ?: TLTagTone.Neutral)
}

@Composable
private fun Samples() = PreviewDicts {
    TLCard {
        TLListRow("一般", trailing = { DictTag("level", "2") })
        TLListRow("严重", trailing = { DictTag("level", "3") })
        TLListRow("已经停用", trailing = { DictTag("level", "0") })
        TLListRow("字典里没有", trailing = { DictTag("level", "9") })
        TLListRow("取不到字典", trailing = { DictTag("none", "3") })
    }
}

@Preview
@Composable
private fun DictTagPreview() = TLTheme { Samples() }

@Preview(locale = "en")
@Composable
private fun DictTagEnglishPreview() = TLTheme { Samples() }

@Preview(fontScale = 2f)
@Composable
private fun DictTagDarkPreview() = TLTheme(dark = true) { Samples() }
