package com.example.a206690_subozihao_rimaniza_project2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a206690_subozihao_rimaniza_project2.ui.CloudScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.DetailScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.EnvironmentScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.HistoryScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.HomeScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.LogActivityScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.MotionScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.ProfileScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.StatisticsScreen
import com.example.a206690_subozihao_rimaniza_project2.ui.TrackerViewModel

/**
 * Project 2 - nine destinations, one ViewModel.
 *
 *   home        dashboard + menu
 *   log         form that adds an item (Room)
 *   history     summary list (Room)
 *   record/{day}  detail, takes an argument
 *   statistics  calculation screen
 *   profile     the data class, editable
 *   environment live air quality (REST API, Retrofit)     <- Project 2
 *   cloud       sync + community feed (Firebase Firestore) <- Project 2
 *   motion      accelerometer step counter (sensor)        <- Project 2
 */
object Routes {
    const val HOME = "home"
    const val LOG = "log"
    const val HISTORY = "history"
    const val STATISTICS = "statistics"
    const val PROFILE = "profile"
    const val RECORD_DETAIL = "record/{day}"
    const val ENVIRONMENT = "environment"
    const val CLOUD = "cloud"
    const val MOTION = "motion"
    fun recordDetail(day: String) = "record/$day"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val trackerViewModel: TrackerViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = trackerViewModel,
                onOpenLog = { navController.navigate(Routes.LOG) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenStatistics = { navController.navigate(Routes.STATISTICS) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenEnvironment = { navController.navigate(Routes.ENVIRONMENT) },
                onOpenCloud = { navController.navigate(Routes.CLOUD) },
                onOpenMotion = { navController.navigate(Routes.MOTION) }
            )
        }

        composable(Routes.ENVIRONMENT) {
            EnvironmentScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CLOUD) {
            CloudScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MOTION) {
            MotionScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LOG) {
            LogActivityScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() },
                onOpenRecord = { day -> navController.navigate(Routes.recordDetail(day)) }
            )
        }

        composable(Routes.STATISTICS) {
            StatisticsScreen(
                viewModel = trackerViewModel,
                onBack = { navController.popBackStack() }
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
