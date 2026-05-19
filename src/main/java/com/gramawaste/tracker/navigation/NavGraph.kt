package com.gramawaste.tracker.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gramawaste.tracker.ui.screen.BlackspotReportScreen
import com.gramawaste.tracker.ui.screen.HomeScreen
import com.gramawaste.tracker.ui.screen.LiveMapScreen
import com.gramawaste.tracker.ui.screen.WasteGuideScreen
import com.gramawaste.tracker.ui.screen.AdminMapScreen

sealed class Screen(val route: String) {
    object Home        : Screen("home")
    object LiveMap     : Screen("live_map")
    object Blackspot   : Screen("blackspot_report")
    object WasteGuide  : Screen("waste_guide")
    object AdminMap    : Screen("admin_map")
}

@Composable
fun GramaNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenMap        = { navController.navigate(Screen.LiveMap.route) },
                onReportBlackspot= { navController.navigate(Screen.Blackspot.route) },
                onWasteGuide     = { navController.navigate(Screen.WasteGuide.route) },
                onAdminMap       = { navController.navigate(Screen.AdminMap.route) }
            )
        }
        composable(Screen.LiveMap.route) {
            LiveMapScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Blackspot.route) {
            BlackspotReportScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.WasteGuide.route) {
            WasteGuideScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.AdminMap.route) {
            AdminMapScreen(onBack = { navController.popBackStack() })
        }
    }
}
