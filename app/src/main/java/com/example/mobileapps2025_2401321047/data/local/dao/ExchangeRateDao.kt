package com.example.mobileapps2025_2401321047.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mobileapps2025_2401321047.data.local.entity.ExchangeRate
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchangeRateDao {

    @Query("SELECT * FROM exchange_rates WHERE currency = :currency")
    fun observe(currency: String): Flow<ExchangeRate?>

    /** Replaces old cached rates with freshly downloaded ones. */
    @Upsert
    suspend fun upsertAll(rates: List<ExchangeRate>)
}
