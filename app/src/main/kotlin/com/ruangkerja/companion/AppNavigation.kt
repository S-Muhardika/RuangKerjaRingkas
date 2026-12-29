package com.ruangkerja.companion

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.screens.*
import com.ruangkerja.companion.ui.assets.*
import com.ruangkerja.companion.ui.theme.*
import androidx.navigation.NavHostController

internal data class NavTab(val route: String, val label: String, val icon: RkrIcon)
internal val TABS = listOf(
    NavTab("home",     "Beranda",   RkrIcon.Home),
    NavTab("activity", "Aktivitas", RkrIcon.Activity),
    NavTab("schedule", "Jadwal",    RkrIcon.Calendar)
)
internal val TAB_ROUTES = TABS.map { it.route }.toSet()

@Composable
internal fun navLabel(route: String): String = when (route) {
    "home" -> Str.navHome
    "activity" -> Str.navActivity
    "schedule" -> Str.navSchedule
    else -> route
}

@Composable
internal fun AppBottomBar(currentRoute: String, nav: NavHostController) {
    NavigationBar(containerColor = AppBgCard, tonalElevation = 0.dp) {
        TABS.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    nav.navigate(tab.route) {
                        launchSingleTop = true
                        popUpTo("home") { saveState = true }
                        restoreState = true
                    }
                },
                icon  = { Icon(tab.icon.vector(), navLabel(tab.route), modifier = Modifier.size(20.dp)) },
                label = { Text(navLabel(tab.route), fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = AppAccent,
                    selectedTextColor   = AppAccent,
                    unselectedIconColor = AppTextMuted,
                    unselectedTextColor = AppTextMuted,
                    indicatorColor      = AppAccentSoft
                )
            )
        }
    }
}
