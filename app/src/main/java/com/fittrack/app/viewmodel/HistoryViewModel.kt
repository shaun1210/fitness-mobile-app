package com.fittrack.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.fittrack.app.data.FitDatabase
import com.fittrack.app.data.entity.RunLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FitDatabase.getDatabase(application)
    private val runLogDao = db.runLogDao()
    private val prefs = application.getSharedPreferences("fittrack_prefs", Context.MODE_PRIVATE)

    val allRunLogs: Flow<List<RunLog>> = runLogDao.getAllRunLogs()

    // Separate walk and run logs
    val walkLogs: Flow<List<RunLog>> = allRunLogs.map { logs ->
        logs.filter { it.activityType == "WALK" }
    }

    val runLogs: Flow<List<RunLog>> = allRunLogs.map { logs ->
        logs.filter { it.activityType == "RUN" }
    }

    // Editable weekly walking goal
    private val _weeklyGoalKm = MutableStateFlow(prefs.getFloat("weekly_goal_km", 20f))
    val weeklyGoalKm: StateFlow<Float> = _weeklyGoalKm

    fun updateWeeklyGoal(newGoal: Float) {
        _weeklyGoalKm.value = newGoal
        prefs.edit().putFloat("weekly_goal_km", newGoal).apply()
    }

    fun getWeeklyRunLogs(): Flow<List<RunLog>> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        val startOfWeek = cal.timeInMillis

        cal.add(Calendar.DAY_OF_YEAR, 7)
        val endOfWeek = cal.timeInMillis

        return runLogDao.getRunsInRange(startOfWeek, endOfWeek)
    }

    // Weekly stats broken out by activity type
    fun getWeeklyWalkDistance(): Flow<Float> {
        return getWeeklyRunLogs().map { logs ->
            logs.filter { it.activityType == "WALK" }
                .sumOf { it.distanceKm.toDouble() }.toFloat()
        }
    }

    fun getWeeklyRunDistance(): Flow<Float> {
        return getWeeklyRunLogs().map { logs ->
            logs.filter { it.activityType == "RUN" }
                .sumOf { it.distanceKm.toDouble() }.toFloat()
        }
    }
}
