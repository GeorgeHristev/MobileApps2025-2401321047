package com.example.mobileapps2025_2401321047.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mobileapps2025_2401321047.data.local.entity.Goal
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    /** The app works with one active goal: the first one created. */
    @Query("SELECT * FROM goals ORDER BY id LIMIT 1")
    fun observeFirst(): Flow<Goal?>

    /** id = 0 → insert a new row, otherwise update the existing one. */
    @Upsert
    suspend fun upsert(goal: Goal)
}
