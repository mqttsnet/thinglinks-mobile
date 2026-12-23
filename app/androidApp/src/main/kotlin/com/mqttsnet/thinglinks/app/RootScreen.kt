package com.mqttsnet.thinglinks.app

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.designsystem.generated.TLIcons
import com.mqttsnet.thinglinks.feature.alarm.AlarmListScreen
import com.mqttsnet.thinglinks.feature.device.DeviceListScreen
import com.mqttsnet.thinglinks.feature.home.HomeScreen
import com.mqttsnet.thinglinks.feature.home.HomeViewModel
import com.mqttsnet.thinglinks.feature.me.MeScreen

private enum class Tab(val route: String, @StringRes val title: Int, @DrawableRes val icon: Int) {
    Home("home", R.string.tab_home, TLIcons.Home),
    Device("device", R.string.tab_device, TLIcons.Devices),
    Alarm("alarm", R.string.tab_alarm, TLIcons.Bell),
    Me("me", R.string.tab_me, TLIcons.User),
}

@Composable
fun RootScreen(client: ThingLinks) {
    val navigation = rememberNavController()
    val current by navigation.currentBackStackEntryAsState()
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = current?.destination?.route == tab.route,
                        onClick = {
                            navigation.navigate(tab.route) {
                                popUpTo(navigation.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.title)) },
                    )
                }
            }
        },
    ) { insets ->
        NavHost(navigation, startDestination = Tab.Home.route, Modifier.padding(insets).consumeWindowInsets(insets)) {
            composable(Tab.Home.route) { HomeScreen(stringResource(Tab.Home.title), viewModel { HomeViewModel(client) }) }
            composable(Tab.Device.route) { DeviceListScreen(stringResource(Tab.Device.title)) }
            composable(Tab.Alarm.route) { AlarmListScreen(stringResource(Tab.Alarm.title)) }
            composable(Tab.Me.route) { MeScreen(stringResource(Tab.Me.title)) }
        }
    }
}
