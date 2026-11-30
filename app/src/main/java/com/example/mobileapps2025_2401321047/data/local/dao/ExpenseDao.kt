package com.example.mobileapps2025_2401321047.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    /** Newest first. */
    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, id DESC")
    fun observeAll(): Flow<List<Expense>>

    /** Expenses between two dates, both inclusive (epoch days). Uses the dateEpochDay index. */
    @Query(
        """
        SELECT * FROM expenses
        WHERE dateEpochDay BETWEEN :fromEpochDay AND :toEpochDay
        ORDER BY dateEpochDay DESC, id DESC
        """,
    )
    fun observeBetween(fromEpochDay: Long, toEpochDay: Long): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    fun observeById(id: Long): Flow<Expense?>

    /** One-time check (not a Flow): is this receipt already saved? Returns the expense id or null. */
    @Query("SELECT id FROM expenses WHERE qrReceiptId = :qrReceiptId LIMIT 1")
    suspend fun findIdByQrReceiptId(qrReceiptId: String): Long?

    @Insert
    suspend fun insertAll(expenses: List<Expense>)

    /** id = 0 → insert a new row, otherwise update the existing one. */
    @Upsert
    suspend fun upsert(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)
}
