package com.fittrack.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fittrack.app.data.dao.CompletionDao
import com.fittrack.app.data.dao.DietPlanDao
import com.fittrack.app.data.dao.ExerciseDao
import com.fittrack.app.data.dao.RoutineDao
import com.fittrack.app.data.dao.RunLogDao
import com.fittrack.app.data.entity.Completion
import com.fittrack.app.data.entity.DietPlan
import com.fittrack.app.data.entity.Exercise
import com.fittrack.app.data.entity.Routine
import com.fittrack.app.data.entity.RunLog

@Database(
    entities = [
        Routine::class, 
        Exercise::class, 
        RunLog::class, 
        Completion::class, 
        DietPlan::class // Added DietPlan entity
    ],
    version = 4, // Incremented for DietPlan schema redesign
    exportSchema = false
)
abstract class FitDatabase : RoomDatabase() {

    abstract fun routineDao(): RoutineDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun runLogDao(): RunLogDao
    abstract fun completionDao(): CompletionDao
    abstract fun dietPlanDao(): DietPlanDao // Added DietPlan DAO

    companion object {
        @Volatile
        private var INSTANCE: FitDatabase? = null

        fun getDatabase(context: Context): FitDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitDatabase::class.java,
                    "fit_track_database"
                )
                // Use destructive migration during development to avoid crash on schema change
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}