package com.example.mobileapps2025_2401321047.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mobileapps2025_2401321047.data.local.entity.SavingsBucket
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsBucketDao {

    /** Buckets in allocation order (priority 1 first). */
    @Query("SELECT * FROM savings_buckets ORDER BY priority")
    fun observeAll(): Flow<List<SavingsBucket>>

    /** Saves all rows in one transaction, so the order never ends up half-updated. */
    @Upsert
    suspend fun upsertAll(buckets: List<SavingsBucket>)
}
