package com.example.a206690_subozihao_rimaniza_lab4.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a206690_subozihao_rimaniza_lab4.ui.DetailScreen
import com.example.a206690_subozihao_rimaniza_lab4.ui.HistoryScreen
import com.example.a206690_subozihao_rimaniza_lab4.ui.HomeScreen
import com.example.a206690_subozihao_rimaniza_lab4.ui.ProfileScreen
import com.example.a206690_subozihao_rimaniza_lab4.ui.TrackerViewModel

/**
 * Lab 4 - Task 1 (navigation).
 *
 * Routes are plain strings held in one object so a typo cannot hide inside a
 * screen. The record detail screen takes an argument, which is the simplest way
 * to pass data from one destination to another.
 */
object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val RECORD_DETAIL = "record/{day}"
    fun recordDetail(day: String) = "record/$day"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    // One ViewModel scoped to the activity: every screen reads the same instance.
    val trackerViewModel: TrackerViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = trackerViewModel,
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() },
                onOpenRecord = { day -> navController.navigate(Routes.recordDetail(day)) }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.RECORD_DETAIL,
            arguments = listOf(navArgument("day") { type = NavType.StringType })
        ) { backStackEntry ->
            val day = backStackEntry.arguments?.getString("day").orEmpty()
            DetailScreen(
                day = day,
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
