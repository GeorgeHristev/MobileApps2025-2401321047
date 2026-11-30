package com.example.mobileapps2025_2401321047.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.mobileapps2025_2401321047.data.local.dao.CategoryDao
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeCategory(id: Long): Flow<Category?>
    suspend fun saveCategory(category: Category)

    /** @return false if the category is still used by expenses (and was NOT deleted). */
    suspend fun deleteCategory(category: Category): Boolean
}

class RoomCategoryRepository @Inject constructor(
    private val dao: CategoryDao,
) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> = dao.observeAll()

    override fun observeCategory(id: Long): Flow<Category?> = dao.observeById(id)

    override suspend fun saveCategory(category: Category) = dao.upsert(category)

    override suspend fun deleteCategory(category: Category): Boolean =
        try {
            dao.delete(category)
            true
        } catch (e: SQLiteConstraintException) {
            // Foreign key RESTRICT: expenses still point to this category.
            false
        }
}
