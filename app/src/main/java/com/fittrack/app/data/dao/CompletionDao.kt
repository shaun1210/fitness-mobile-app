package com.fittrack.app.data.dao

import androidx.room.*
import com.fittrack.app.data.entity.Completion
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: Completion)

    @Update
    suspend fun updateCompletion(completion: Completion)

    @Query("SELECT * FROM completions WHERE date = :date")
    fun getCompletionsForDate(date: String): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE date = :date AND exerciseId = :exerciseId LIMIT 1")
    suspend fun getCompletion(date: String, exerciseId: Int): Completion?
}
