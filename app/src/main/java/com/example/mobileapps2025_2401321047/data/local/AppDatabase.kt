package com.example.mobileapps2025_2401321047.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mobileapps2025_2401321047.data.local.dao.CategoryDao
import com.example.mobileapps2025_2401321047.data.local.dao.ExchangeRateDao
import com.example.mobileapps2025_2401321047.data.local.dao.ExpenseDao
import com.example.mobileapps2025_2401321047.data.local.dao.GoalDao
import com.example.mobileapps2025_2401321047.data.local.dao.SavingsBucketDao
import com.example.mobileapps2025_2401321047.data.local.dao.UserProfileDao
import com.example.mobileapps2025_2401321047.data.local.entity.Category
import com.example.mobileapps2025_2401321047.data.local.entity.ExchangeRate
import com.example.mobileapps2025_2401321047.data.local.entity.Expense
import com.example.mobileapps2025_2401321047.data.local.entity.Goal
import com.example.mobileapps2025_2401321047.data.local.entity.SavingsBucket
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile

/**
 * The Room database = single source of truth of the app.
 * Room generates the implementation (AppDatabase_Impl) with KSP at compile time.
 * Enums (SavingMode, BucketType) are stored by Room as their name (TEXT), no converter needed.
 * The schema of every version is exported to app/schemas/ (needed for future migrations).
 */
@Database(
    entities = [
        UserProfile::class,
        Category::class,
        Expense::class,
        Goal::class,
        SavingsBucket::class,
        ExchangeRate::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun goalDao(): GoalDao
    abstract fun savingsBucketDao(): SavingsBucketDao
    abstract fun exchangeRateDao(): ExchangeRateDao

    companion object {
        const val NAME = "finance_advisor.db"
    }
}
