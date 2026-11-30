package com.example.mobileapps2025_2401321047.di

import android.content.Context
import androidx.room.Room
import com.example.mobileapps2025_2401321047.data.local.AppDatabase
import com.example.mobileapps2025_2401321047.data.local.dao.CategoryDao
import com.example.mobileapps2025_2401321047.data.local.dao.ExchangeRateDao
import com.example.mobileapps2025_2401321047.data.local.dao.ExpenseDao
import com.example.mobileapps2025_2401321047.data.local.dao.GoalDao
import com.example.mobileapps2025_2401321047.data.local.dao.SavingsBucketDao
import com.example.mobileapps2025_2401321047.data.local.dao.UserProfileDao
import com.example.mobileapps2025_2401321047.data.local.seed.SeedDatabaseCallback
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Tells Hilt how to create the database (one instance for the whole app) and its DAOs. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        seedCallback: SeedDatabaseCallback,
    ): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addCallback(seedCallback)
            .build()

    @Provides fun provideUserProfileDao(db: AppDatabase): UserProfileDao = db.userProfileDao()

    @Provides fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()

    @Provides fun provideGoalDao(db: AppDatabase): GoalDao = db.goalDao()

    @Provides fun provideSavingsBucketDao(db: AppDatabase): SavingsBucketDao = db.savingsBucketDao()

    @Provides fun provideExchangeRateDao(db: AppDatabase): ExchangeRateDao = db.exchangeRateDao()
}
