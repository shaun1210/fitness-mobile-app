package com.fittrack.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "run_logs")
data class RunLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val dateMillis: Long,
    val distanceKm: Float,
    val durationMillis: Long,
    val avgPaceMinPerKm: Float,
    val activityType: String,
    val caloriesBurnt: Float,
    val pathPointsJson: String // Stores coordinates as "[lat,lng;lat,lng]" to render the 2D path later
)