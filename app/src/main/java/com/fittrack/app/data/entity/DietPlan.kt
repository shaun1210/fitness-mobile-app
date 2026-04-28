package com.fittrack.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diet_plans")
data class DietPlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val planName: String,
    val planType: String,           // "BULKING" or "CUTTING"
    val calorieGoal: Int,
    val selectedFoodsJson: String,  // JSON: [{"name":"Grilled Chicken Breast","servingGrams":200}, ...]
    val isSelected: Boolean = false
)