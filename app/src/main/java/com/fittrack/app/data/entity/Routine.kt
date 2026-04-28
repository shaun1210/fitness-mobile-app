package com.fittrack.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val assignedDays: String // Comma separated: "MONDAY,WEDNESDAY,FRIDAY"
)
