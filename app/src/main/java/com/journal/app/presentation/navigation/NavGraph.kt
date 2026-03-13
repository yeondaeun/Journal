package com.journal.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.journal.app.presentation.editor.EditorScreen
import com.journal.app.presentation.home.HomeScreen
import com.journal.app.presentation.settings.SettingsScreen
import com.journal.app.presentation.statistics.StatisticsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Editor : Screen("editor/{journalId}") {
        fun createRoute(journalId: Long = -1L) = "editor/$journalId"
    }
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
}

@Composable
fun JournalNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToEditor = { journalId ->
                    navController.navigate(Screen.Editor.createRoute(journalId))
                },
                onNavigateToStatistics = {
                    navController.navigate(Screen.Statistics.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.Editor.route,
            arguments = listOf(
                navArgument("journalId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val journalId = backStackEntry.arguments?.getLong("journalId") ?: -1L
            EditorScreen(
                journalId = journalId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Statistics.route) {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
