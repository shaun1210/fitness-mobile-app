package com.fittrack.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fittrack.app.data.FitDatabase
import com.fittrack.app.data.entity.Completion
import com.fittrack.app.data.entity.Exercise
import com.fittrack.app.data.entity.Routine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FitDatabase.getDatabase(application)
    private val routineDao = db.routineDao()
    private val exerciseDao = db.exerciseDao()
    private val completionDao = db.completionDao()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val todayStr = dateFormat.format(Date())

    // Get the current day name in uppercase to match the stored format
    private val dayName: String = run {
        val calendar = Calendar.getInstance()
        calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.ENGLISH)
            ?.uppercase() ?: ""
    }

    // Today's routine — reactive Flow from the database
    private val _todayRoutines = routineDao.getRoutinesForDay(dayName)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _todayRoutine = MutableStateFlow<Routine?>(null)
    val todayRoutine: StateFlow<Routine?> = _todayRoutine

    // Exercises — reactively updates when the routine changes
    val exercises: StateFlow<List<Exercise>> = _todayRoutines
        .flatMapLatest { routines ->
            val routine = routines.firstOrNull()
            _todayRoutine.value = routine
            if (routine != null) {
                exerciseDao.getExercisesForRoutine(routine.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Completions for today — reactively updates
    val completions: StateFlow<Map<Int, Boolean>> = completionDao.getCompletionsForDate(todayStr)
        .map { compList -> compList.associate { it.exerciseId to it.completed } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun toggleCompletion(exerciseId: Int, isCompleted: Boolean) {
        val routine = _todayRoutine.value ?: return
        viewModelScope.launch {
            val existing = completionDao.getCompletion(todayStr, exerciseId)
            if (existing != null) {
                completionDao.updateCompletion(existing.copy(completed = isCompleted))
            } else {
                completionDao.insertCompletion(
                    Completion(
                        date = todayStr,
                        exerciseId = exerciseId,
                        routineId = routine.id,
                        completed = isCompleted
                    )
                )
            }
        }
    }
}
