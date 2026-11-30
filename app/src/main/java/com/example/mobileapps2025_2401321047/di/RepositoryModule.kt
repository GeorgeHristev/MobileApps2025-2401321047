package com.example.mobileapps2025_2401321047.di

import com.example.mobileapps2025_2401321047.data.repository.CategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.ExchangeRateRepository
import com.example.mobileapps2025_2401321047.data.repository.ExpenseRepository
import com.example.mobileapps2025_2401321047.data.repository.GoalRepository
import com.example.mobileapps2025_2401321047.data.repository.ProfileRepository
import com.example.mobileapps2025_2401321047.data.repository.RoomCategoryRepository
import com.example.mobileapps2025_2401321047.data.repository.RoomExchangeRateRepository
import com.example.mobileapps2025_2401321047.data.repository.RoomExpenseRepository
import com.example.mobileapps2025_2401321047.data.repository.RoomGoalRepository
import com.example.mobileapps2025_2401321047.data.repository.RoomProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * "When someone asks for interface X, give them implementation Y."
 * @Binds is used (not @Provides) because Hilt can already build the Room* classes via @Inject constructor.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindProfileRepository(impl: RoomProfileRepository): ProfileRepository

    @Binds @Singleton
    abstract fun bindCategoryRepository(impl: RoomCategoryRepository): CategoryRepository

    @Binds @Singleton
    abstract fun bindExpenseRepository(impl: RoomExpenseRepository): ExpenseRepository

    @Binds @Singleton
    abstract fun bindGoalRepository(impl: RoomGoalRepository): GoalRepository

    @Binds @Singleton
    abstract fun bindExchangeRateRepository(impl: RoomExchangeRateRepository): ExchangeRateRepository
}
