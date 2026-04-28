package com.fittrack.app.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Home")
    object Routines : Screen("routines", "Routines")
    object Diet : Screen("diet", "Diet Plan") // New Route
    object Run : Screen("run", "Run Tracker")
    object History : Screen("history", "History")
    
    object AddEditRoutine : Screen("addEditRoutine/{routineId}", "Edit Routine") {
        fun createRoute(routineId: Int = -1) = "addEditRoutine/$routineId"
    }
}