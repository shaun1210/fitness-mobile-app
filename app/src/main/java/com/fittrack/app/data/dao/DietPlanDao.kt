package com.fittrack.app.data.dao

import androidx.room.*
import com.fittrack.app.data.entity.DietPlan
import kotlinx.coroutines.flow.Flow

@Dao
interface DietPlanDao {
    @Query("SELECT * FROM diet_plans")
    fun getAllDietPlans(): Flow<List<DietPlan>>

    @Query("SELECT * FROM diet_plans WHERE planType = :planType")
    fun getDietPlansByType(planType: String): Flow<List<DietPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDietPlan(plan: DietPlan)

    @Update
    suspend fun updateDietPlan(plan: DietPlan)

    @Delete
    suspend fun deleteDietPlan(plan: DietPlan)
    
    @Query("UPDATE diet_plans SET isSelected = (id = :planId) WHERE planType = :planType")
    suspend fun selectActivePlan(planId: Int, planType: String)
}