package com.mgalihpp.kelasku.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.mgalihpp.kelasku.ui.navigation.Screen
import com.mgalihpp.kelasku.ui.screens.dashboard.DashboardScreen
import com.mgalihpp.kelasku.ui.screens.pomodoro.PomodoroScreen
import com.mgalihpp.kelasku.ui.screens.schedule.ScheduleScreen
import com.mgalihpp.kelasku.ui.screens.settings.SettingsScreen
import com.mgalihpp.kelasku.ui.screens.tasks.TasksScreen

data class BottomNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem(
        title = "Beranda",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        route = "home"
    ),
    BottomNavItem(
        title = "Jadwal",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        route = "schedule"
    ),
    BottomNavItem(
        title = "Tugas",
        selectedIcon = Icons.Filled.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        route = "tasks"
    ),
    BottomNavItem(
        title = "Pomodoro",
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        route = "pomodoro"
    ),
    BottomNavItem(
        title = "Pengaturan",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        route = "settings"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                bottomNavItems.forEachIndexed { index, item ->
                    val isSelected = selectedIndex == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedIndex = index },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        },
                        label = { 
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedIndex) {
            0 -> DashboardScreen(
                modifier = Modifier.padding(innerPadding),
                onNavigateToAddTask = { navController.navigate(Screen.AddTask.route) },
                onNavigateToAddCourse = { navController.navigate(Screen.AddCourse.route) }
            )
            1 -> ScheduleScreen(
                modifier = Modifier.padding(innerPadding),
                onNavigateToAddCourse = { navController.navigate(Screen.AddCourse.route) },
                onNavigateToEditCourse = { courseId ->
                    navController.navigate(Screen.EditCourse.createRoute(courseId))
                }
            )
            2 -> TasksScreen(
                modifier = Modifier.padding(innerPadding),
                onNavigateToAddTask = { navController.navigate(Screen.AddTask.route) },
                onNavigateToEditTask = { taskId ->
                    navController.navigate(Screen.EditTask.createRoute(taskId))
                }
            )
            3 -> PomodoroScreen(
                modifier = Modifier.padding(innerPadding)
            )
            4 -> SettingsScreen(
                modifier = Modifier.padding(innerPadding),
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
