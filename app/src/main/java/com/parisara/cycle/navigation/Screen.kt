package com.parisara.cycle.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object HomeMap : Screen("home_map")
    object ActiveRide : Screen("active_ride")
    object EcoStats : Screen("eco_stats")
    object PitStop : Screen("pit_stop")
    object Buddy : Screen("buddy")
    object Profile : Screen("profile")
}

data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.HomeMap.route, Icons.Default.Map, "Map"),
    BottomNavItem(Screen.EcoStats.route, Icons.Default.Eco, "Eco Stats"),
    BottomNavItem(Screen.PitStop.route, Icons.Default.BuildCircle, "Pit Stops"),
    BottomNavItem(Screen.Profile.route, Icons.Default.Person, "Profile")
)