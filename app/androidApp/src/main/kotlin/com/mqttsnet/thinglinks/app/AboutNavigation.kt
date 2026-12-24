package com.mqttsnet.thinglinks.app

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mqttsnet.thinglinks.feature.me.about.AboutScreen
import com.mqttsnet.thinglinks.feature.me.about.LicenseBook
import com.mqttsnet.thinglinks.feature.me.about.LicenseListScreen
import com.mqttsnet.thinglinks.feature.me.about.LicenseScreen

internal const val ABOUT = "about"
private const val LICENSES = "licenses"

/** 关于和开源许可 */
internal fun NavGraphBuilder.aboutPages(navigation: NavController) {
    composable(ABOUT) { AboutScreen(BuildConfig.TERMS_URL, BuildConfig.PRIVACY_URL, onOpenLicenses = { navigation.open(LICENSES) }, onBack = navigation::back) }
    composable(LICENSES) { LicenseListScreen(rememberLicenses().components, onOpen = { navigation.open("$LICENSES/${Uri.encode(it.name)}") }, onBack = navigation::back) }
    composable("$LICENSES/{name}") { entry ->
        val book = rememberLicenses()
        val license = book.components.find { it.name == entry.arguments?.getString("name") } ?: return@composable
        LicenseScreen(license, book.paragraphs(license), onBack = navigation::back)
    }
}

/** 由 scripts/generate-licenses.mjs 生成 */
@Composable
private fun rememberLicenses(): LicenseBook {
    val resources = LocalResources.current
    return remember(resources) { LicenseBook.parse(resources.openRawResource(R.raw.licenses).bufferedReader().use { it.readText() }) }
}
