package com.mgalihpp.kelasku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mgalihpp.kelasku.ui.screens.auth.LoginScreen
import com.mgalihpp.kelasku.ui.screens.classselection.ClassSelectionScreen
import com.mgalihpp.kelasku.ui.screens.dashboard.DashboardScreen
import com.mgalihpp.kelasku.ui.screens.main.MainScreen
import com.mgalihpp.kelasku.ui.screens.onboarding.OnboardingScreen
import com.mgalihpp.kelasku.ui.screens.pomodoro.PomodoroScreen
import com.mgalihpp.kelasku.ui.screens.schedule.AddCourseScreen
import com.mgalihpp.kelasku.ui.screens.schedule.ScheduleScreen
import com.mgalihpp.kelasku.ui.screens.tasks.AddTaskScreen
import com.mgalihpp.kelasku.ui.screens.tasks.TasksScreen

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object ClassSelection : Screen("class_selection")
    object Main : Screen("main")
    object Dashboard : Screen("dashboard")
    object Schedule : Screen("schedule")
    object AddCourse : Screen("add_course")
    object EditCourse : Screen("edit_course/{courseId}") {
        fun createRoute(courseId: String) = "edit_course/$courseId"
    }
    object Tasks : Screen("tasks")
    object AddTask : Screen("add_task")
    object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(taskId: String) = "edit_task/$taskId"
    }
    object Pomodoro : Screen("pomodoro")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.ClassSelection.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ClassSelection.route) {
            ClassSelectionScreen(
                onSelectionComplete = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.ClassSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            MainScreen(navController = navController)
        }

        composable(Screen.AddCourse.route) {
            AddCourseScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditCourse.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            AddCourseScreen(
                courseId = courseId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AddTask.route) {
            AddTaskScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditTask.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            AddTaskScreen(
                taskId = taskId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
