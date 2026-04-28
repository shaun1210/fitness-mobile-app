package com.fittrack.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fittrack.app.data.FitDatabase
import com.fittrack.app.data.entity.Exercise
import com.fittrack.app.data.entity.Routine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class RoutineViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FitDatabase.getDatabase(application)
    private val routineDao = db.routineDao()
    private val exerciseDao = db.exerciseDao()

    val allRoutines: Flow<List<Routine>> = routineDao.getAllRoutines()

    fun getExercisesForRoutine(routineId: Int): Flow<List<Exercise>> {
        return exerciseDao.getExercisesForRoutine(routineId)
    }
    
    suspend fun getRoutineById(id: Int): Routine? {
        return routineDao.getRoutineById(id)
    }

    fun saveRoutineWithExercises(routine: Routine, exercises: List<Exercise>) {
        viewModelScope.launch {
            val routineId = routineDao.insertRoutine(routine).toInt()
            if (routine.id > 0) {
                // If it's an update, clear old exercises first
                exerciseDao.deleteExercisesForRoutine(routine.id)
            }
            val newExercises = exercises.map { it.copy(routineId = if(routine.id > 0) routine.id else routineId) }
            exerciseDao.insertExercises(newExercises)
        }
    }

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            routineDao.deleteRoutine(routine)
        }
    }
}
