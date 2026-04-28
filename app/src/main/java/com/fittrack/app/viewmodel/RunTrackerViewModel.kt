package com.fittrack.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fittrack.app.data.FitDatabase
import com.fittrack.app.data.entity.RunLog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RunTrackerViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FitDatabase.getDatabase(application)
    private val runLogDao = db.runLogDao()

    private val _isTracking = MutableStateFlow(false)
    val isTracking: StateFlow<Boolean> = _isTracking

    private val _durationMillis = MutableStateFlow(0L)
    val durationMillis: StateFlow<Long> = _durationMillis

    private val _distanceKm = MutableStateFlow(0f)
    val distanceKm: StateFlow<Float> = _distanceKm

    private val _speedKmh = MutableStateFlow(0f)
    val speedKmh: StateFlow<Float> = _speedKmh

    private val _caloriesBurnt = MutableStateFlow(0f)
    val caloriesBurnt: StateFlow<Float> = _caloriesBurnt

    private val _activityMode = MutableStateFlow("WALK") 
    val activityMode: StateFlow<String> = _activityMode

    // Exposed path points for Canvas rendering (lat, lng pairs)
    private val _pathPoints = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val pathPoints: StateFlow<List<Pair<Double, Double>>> = _pathPoints

    // Internal list for building
    private val pathPointsList = mutableListOf<Pair<Double, Double>>()

    private var timerJob: Job? = null
    private val userWeightKg = 75f // Default weight for calorie math

    fun toggleTracking() {
        if (_isTracking.value) stopTracking() else startTracking()
    }

    private fun startTracking() {
        _isTracking.value = true
        _distanceKm.value = 0f
        _durationMillis.value = 0L
        _speedKmh.value = 0f
        _caloriesBurnt.value = 0f
        pathPointsList.clear()
        _pathPoints.value = emptyList()
        
        timerJob = viewModelScope.launch {
            while (_isTracking.value) {
                delay(1000)
                _durationMillis.value += 1000
            }
        }
    }

    fun updateLocationData(dist: Float, speed: Float, lat: Double, lng: Double) {
        if (_isTracking.value) {
            _distanceKm.value += dist
            _speedKmh.value = speed
            
            pathPointsList.add(Pair(lat, lng))
            _pathPoints.value = pathPointsList.toList() // Emit copy for recomposition

            // Smart Mode Switching: Threshold 9.0 km/h
            _activityMode.value = if (speed > 9.0f) "RUN" else "WALK"

            // Calorie Math: MET * weight * time_hrs
            // Walking MET ~3.5, Running MET ~10.0
            val met = if (_activityMode.value == "RUN") 10.0f else 3.5f
            val hourlyBurn = met * userWeightKg
            _caloriesBurnt.value += hourlyBurn / 3600f // Per second burn
        }
    }

    private fun stopTracking() {
        _isTracking.value = false
        timerJob?.cancel()
        saveRun()
        // Keep pathPoints visible after stopping so user can see the route
    }

    private fun saveRun() {
        val dist = _distanceKm.value
        val dur = _durationMillis.value
        if (dist > 0.01f) {
            viewModelScope.launch {
                runLogDao.insertRunLog(
                    RunLog(
                        dateMillis = System.currentTimeMillis(),
                        distanceKm = dist,
                        durationMillis = dur,
                        avgPaceMinPerKm = if (dist > 0) (dur / 60000f) / dist else 0f,
                        activityType = _activityMode.value,
                        caloriesBurnt = _caloriesBurnt.value,
                        pathPointsJson = pathPointsList.joinToString(";") { "${it.first},${it.second}" }
                    )
                )
            }
        }
    }
}