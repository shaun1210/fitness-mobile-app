package com.fittrack.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fittrack.app.ui.screens.*

@Composable
fun FitTrackNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Routines.route) { RoutineScreen(navController) }
            composable(Screen.Diet.route) { DietPlanScreen(navController) }
            composable(
                route = Screen.AddEditRoutine.route,
                arguments = listOf(navArgument("routineId") { type = NavType.IntType; defaultValue = -1 })
            ) { backStackEntry ->
                val routineId = backStackEntry.arguments?.getInt("routineId") ?: -1
                AddEditRoutineScreen(navController, routineId)
            }
            composable(Screen.Run.route) { RunTrackerScreen(navController) }
            composable(Screen.History.route) { HistoryScreen(navController) }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        Screen.Home,
        Screen.Routines,
        Screen.Diet,
        Screen.Run,
        Screen.History
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    if (currentRoute?.startsWith("addEditRoutine") == true) return

    NavigationBar {
        items.forEach { screen ->
            val isSelected = currentRoute == screen.route
            NavigationBarItem(
                icon = { 
                    val icon = when(screen) {
                        Screen.Home -> Icons.Default.Home
                        Screen.Routines -> Icons.Default.DateRange
                        Screen.Diet -> Icons.Default.List
                        Screen.Run -> Icons.Default.PlayArrow
                        Screen.History -> Icons.Default.Refresh
                        else -> Icons.Default.Home
                    }
                    Icon(imageVector = icon, contentDescription = screen.title)
                },
                label = { Text(screen.title) },
                selected = isSelected,
                onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}