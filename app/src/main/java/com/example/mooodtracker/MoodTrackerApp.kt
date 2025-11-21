package com.example.mooodtracker

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mooodtracker.data.MoodDatabase
import com.example.mooodtracker.data.MoodRepository
import com.example.mooodtracker.ui.MoodViewModel
import com.example.mooodtracker.ui.MoodViewModelFactory
import com.example.mooodtracker.ui.screens.DetailScreen
import com.example.mooodtracker.ui.screens.MainScreen
import com.example.mooodtracker.ui.screens.WeeklyReportScreen

@Composable
fun MoodTrackerApp(database: MoodDatabase) {
    val navController = rememberNavController()
    val repository = MoodRepository(database.moodDao())
    val viewModel: MoodViewModel = viewModel(
        factory = MoodViewModelFactory(repository)
    )

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(
                viewModel = viewModel,
                onNavigateToDetail = { moodId ->
                    navController.navigate("detail/$moodId")
                },
                onNavigateToReport = {
                    navController.navigate("report")
                }
            )
        }

        composable(
            route = "detail/{moodId}",
            arguments = listOf(navArgument("moodId") { type = NavType.LongType })
        ) { backStackEntry ->
            val moodId = backStackEntry.arguments?.getLong("moodId") ?: 0L
            DetailScreen(
                viewModel = viewModel,
                moodId = moodId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("report") {
            WeeklyReportScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}