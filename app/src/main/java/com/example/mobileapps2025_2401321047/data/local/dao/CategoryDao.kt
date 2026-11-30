package com.example.mobileapps2025_2401321047.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    /** Essential categories first, then alphabetically. */
    @Query("SELECT * FROM categories ORDER BY isEssential DESC, name")
    fun observeAll(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    fun observeById(id: Long): Flow<Category?>

    @Insert
    suspend fun insertAll(categories: List<Category>)

    /** id = 0 → insert a new row, otherwise update the existing one. */
    @Upsert
    suspend fun upsert(category: Category)

    /** Fails (SQLiteConstraintException) if expenses still use this category – see Expense FK. */
    @Delete
    suspend fun delete(category: Category)
}
